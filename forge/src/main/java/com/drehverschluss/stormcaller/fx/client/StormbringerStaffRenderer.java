package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.Stormcaller;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * Stormbringer Staff in the hand: the 3D model plus small arcs that jump between the crystal and the tines every 1 to 3
 * seconds for a few ticks ({@link StormbringerStaffArcs}, common).
 * <p>
 * Why an item renderer: the arcs are drawn in the item's own space, right after the hand transform of the item model,
 * so they sit exactly on the crystal in every hand view (first person, third person, other players, armor stands and
 * mobs holding it), follow every Better Combat or Spell Engine pose and need no entity, bone or network data. The item
 * model ({@code staff_stormbringer.json}) stays a normal model: only for the four hand contexts the baked model is
 * wrapped so that Minecraft calls this renderer; inventory, item frame and ground keep the plain model (no arcs there).
 * Client only, nothing is sent over the network. Switched off in {@code config/stormcaller/client.json} ({@code items.crystal_arcs}),
 * the hand uses the plain model again.
 */
public final class StormbringerStaffRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation ITEM_ID = Stormcaller.id("staff_stormbringer");
    /** The 3D model, loaded on its own so this renderer can draw its quads. */
    // Forge 1.20.1: extra models are registered and looked up by plain ResourceLocation
    public static final ResourceLocation IN_HAND = Stormcaller.id("item/staff_stormbringer_in_hand");

    private static StormbringerStaffRenderer instance;
    /** The hand renderer is attached to the item ({@link #attach}); only then do the hand contexts ask for it. */
    private static volatile boolean attached;

    private StormbringerStaffRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    // ------------------------------------------------------------------ registration (client mod bus)

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(IN_HAND);
    }

    /** Hand contexts get a model that asks for this renderer; everything else stays as baked. */
    public static void wrapModel(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        ModelResourceLocation key = new ModelResourceLocation(ITEM_ID, "inventory");
        BakedModel original = models.get(key);
        if (original == null) {
            return;
        }
        models.put(key, new BakedModelWrapper<>(original) {
            @Override
            public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
                BakedModel transformed = originalModel.applyTransform(context, poseStack, leftHand);
                if (attached && StormbringerStaffArcs.isHand(context) && StormcallerClientConfig.crystalArcs()) {
                    return new BakedModelWrapper<>(transformed) {
                        @Override
                        public boolean isCustomRenderer() {
                            return true;
                        }
                    };
                }
                return transformed;
            }
        });
    }

    /**
     * Client setup: attaches this renderer to the item (1.21.1: RegisterClientExtensionsEvent). On Forge 1.20.1 the
     * extensions come from {@code Item#initializeClient} of the item class, and that class is Spell Engine's staff (it
     * sets no extensions of its own). So the result goes straight into the field Forge fills from initializeClient
     * ({@code Item.renderProperties}, read by {@code IClientItemExtensions.of}). Without it the wrapped hand model would
     * ask for a custom renderer that does not exist and the staff would be invisible in the hand.
     */
    public static void attach() {
        Item item = BuiltInRegistries.ITEM.get(ITEM_ID);
        if (item == Items.AIR) {
            return;
        }
        try {
            Object current = item.getRenderPropertiesInternal();
            if (current != null) {
                Stormcaller.LOGGER.warn("Stormbringer Staff already has client extensions ({}), crystal arcs left out", current);
                return;
            }
            ObfuscationReflectionHelper.setPrivateValue(Item.class, item, extensions(), "renderProperties");
            attached = true;
        } catch (RuntimeException e) {
            Stormcaller.LOGGER.error("Stormbringer Staff: could not attach the hand renderer, crystal arcs left out", e);
        }
    }

    private static IClientItemExtensions extensions() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (instance == null) {
                    instance = new StormbringerStaffRenderer();
                }
                return instance;
            }
        };
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel model = mc.getModelManager().getModel(IN_HAND);
        ItemRenderer items = mc.getItemRenderer();
        // the same calls as ItemRenderer.render uses for a normal item model (the pose is already in item space)
        for (BakedModel pass : model.getRenderPasses(stack, true)) {
            for (RenderType type : pass.getRenderTypes(stack, true)) {
                VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil());
                items.renderModelLists(pass, stack, light, overlay, pose, vc);
            }
        }
        StormbringerStaffArcs.render(stack, context, pose, buffers);
    }
}
