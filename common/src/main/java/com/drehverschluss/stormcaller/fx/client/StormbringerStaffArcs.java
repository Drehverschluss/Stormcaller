package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.client.ShaderCompat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Stormbringer Staff in the hand: small arcs that jump between the crystal and the tines every 1 to 3 seconds for a few
 * ticks. Drawn in the item's own space, right after the 3D model of the hand view, by the item renderer of the loader
 * module (NeoForge: {@code StormbringerStaffRenderer}), so they sit exactly on the crystal in every hand view and
 * follow every pose. Client only, nothing is sent over the network.
 */
public final class StormbringerStaffArcs {
    /** Crystal colour of the tier 2/3 robes (gem2 of robe_palette.json) for the glow, white core like all arcs. */
    private static final int GLOW_R = 0x6a, GLOW_G = 0xe6, GLOW_B = 0xff;
    /** Bursts: one per window of {@link #WINDOW} ticks, starting between tick 5 and 25 of it (so 1 to 3 s apart). */
    private static final int WINDOW = 40;
    private static final double MAX_DISTANCE = 48.0;

    private StormbringerStaffArcs() {}

    /** The four hand views: only there the staff shows its 3D model with arcs. */
    public static boolean isHand(ItemDisplayContext context) {
        return context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }

    /** Draws the arcs of a staff after its model, unless in a GUI player preview or the shadow pass of a shader. */
    public static void render(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && !ShaderCompat.renderingShadowPass()
                && RenderSystem.getVertexSorting() != VertexSorting.ORTHOGRAPHIC_Z) {   // not in a GUI player preview
            arcs(stack, context, pose, buffers, mc.level.getGameTime());
        }
    }

    private static void arcs(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, long time) {
        // every holder has its own ItemStack object: its identity spreads the bursts of several holders apart
        long seed = System.identityHashCode(stack) * 0x9E3779B97F4A7C15L;
        long shifted = time + Math.floorMod(seed >>> 17, WINDOW);
        long window = Math.floorDiv(shifted, WINDOW);
        long h = mix(seed ^ window);
        int start = 5 + (int) Math.floorMod(h, 21);
        int duration = 3 + (int) Math.floorMod(h >>> 12, 3);
        int local = (int) (shifted - window * WINDOW) - start;
        if (local < 0 || local >= duration) {
            return;
        }
        Matrix4f m = pose.last().pose();
        Vector3f crystal = m.transformPosition(0.5F, 0.85F, 0.5F, new Vector3f());
        if (crystal.lengthSquared() > MAX_DISTANCE * MAX_DISTANCE) {
            return;
        }
        // camera position in item space (view space has the camera at its origin), so the strips face the camera
        Vector3f cam = new Matrix4f(m).invert().transformPosition(0.0F, 0.0F, 0.0F, new Vector3f());
        Vec3 camPos = new Vec3(cam.x, cam.y, cam.z);
        Matrix4f drawMatrix = new Matrix4f(m).translate(cam);
        boolean firstPerson = context.firstPerson();
        float fade = local == duration - 1 ? 0.55F : 1.0F;
        float alpha = (firstPerson ? 0.6F : 0.95F) * fade;
        float widthScale = firstPerson ? 0.75F : 1.0F;
        RandomSource burst = RandomSource.create(h);
        int count = burst.nextFloat() < 0.3F ? 2 : 1;
        VertexConsumer vc = buffers.getBuffer(FxRenderTypes.ARC);
        for (int i = 0; i < count; i++) {
            // the path of an arc stays for the whole burst, its zigzag changes every tick (flicker)
            RandomSource path = RandomSource.create(mix(h + 31L * i));
            RandomSource jag = RandomSource.create(mix(h + 31L * i + 7919L * local));
            Vec3[] ends = endpoints(path);
            List<Vec3> points = ArcGeometry.jagged(ends[0], ends[1], 0.35F, 0.3F / 16.0F, 0.22F / 16.0F, 6, jag);
            ArcGeometry.strip(vc, drawMatrix, camPos, points, 0.16F / 16.0F * widthScale, 0.62F / 16.0F * widthScale, alpha,
                    false, GLOW_R, GLOW_G, GLOW_B);
        }
    }

    /**
     * Start and end of one arc in item space (model units / 16), from the faces of staff_stormbringer_in_hand.json:
     * crystal side x 7.25 / 8.75, y 12.25-15, z 7.5-8.5; tines (front plates z 8.5-9, back plates z 7-7.5) with the hook
     * end at x 7 / 9, y 14.25-15 and the inner face of the outer part at x 6.5 / 9.5, y 12.75-14; crystal tip at y 16.
     */
    private static Vec3[] endpoints(RandomSource r) {
        boolean right = r.nextBoolean();
        double side = right ? 1.0 : -1.0;
        double plateZ = r.nextBoolean() ? 8.75 : 7.25;
        int kind = r.nextInt(5);
        Vec3 a;
        Vec3 b;
        if (kind == 4) {
            // from the tip of the crystal over to the top of a hook
            a = new Vec3(8.0 + side * 0.15, 16.0, 8.0);
            b = new Vec3(8.0 + side * 1.9, 15.0, plateZ);
        } else {
            double y = 12.7 + r.nextDouble() * 2.0;
            a = new Vec3(8.0 + side * 0.75, y, 7.6 + r.nextDouble() * 0.8);
            b = kind < 2
                    ? new Vec3(8.0 + side * 1.0, 14.35 + r.nextDouble() * 0.55, plateZ)      // hook end
                    : new Vec3(8.0 + side * 1.5, 12.85 + r.nextDouble() * 1.05, plateZ);     // inner face of the tine
        }
        return new Vec3[]{a.scale(1.0 / 16.0), b.scale(1.0 / 16.0)};
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
