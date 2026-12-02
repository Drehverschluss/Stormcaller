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
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Stormbringer Staff in the hand (NeoForge part): the 3D model plus the crystal arcs of {@link StormbringerStaffArcs}.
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
    public static final ModelResourceLocation IN_HAND = ModelResourceLocation.standalone(Stormcaller.id("item/staff_stormbringer_in_hand"));

    private static StormbringerStaffRenderer instance;

    private StormbringerStaffRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    // ------------------------------------------------------------------ registration (client mod bus)

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(IN_HAND);
    }

    /** Hand contexts get a model that asks for this renderer; everything else stays as baked. */
    public static void wrapModel(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        ModelResourceLocation key = ModelResourceLocation.inventory(ITEM_ID);
        BakedModel original = models.get(key);
        if (original == null) {
            return;
        }
        models.put(key, new BakedModelWrapper<>(original) {
            @Override
            public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
                BakedModel transformed = originalModel.applyTransform(context, poseStack, leftHand);
                if (StormbringerStaffArcs.isHand(context) && StormcallerClientConfig.crystalArcs()) {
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

    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        Item item = BuiltInRegistries.ITEM.get(ITEM_ID);
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (instance == null) {
                    instance = new StormbringerStaffRenderer();
                }
                return instance;
            }
        }, item);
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
