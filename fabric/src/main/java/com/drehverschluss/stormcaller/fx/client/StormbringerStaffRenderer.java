package com.drehverschluss.stormcaller.fx.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Stormbringer Staff on Fabric (item renderer for every view, see {@link StormbringerBakedModel}). Draws what NeoForge
 * draws for the same view:
 * <ul>
 *   <li>a view with an own model (inventory: the flat icon) like a normal item model,</li>
 *   <li>all other views the 3D model, the crystal layer with its own light (NeoForge: {@code neoforge_data} light 15, baked
 *   into the quads; the brighter of the two values per channel, as NeoForge's quad lighting does),</li>
 *   <li>in the four hand views also the crystal arcs ({@link StormbringerStaffArcs}), unless switched off in
 *   {@code client.json} ({@code items.crystal_arcs}).</li>
 * </ul>
 * Render type and foil buffer as for every non-block item on NeoForge ({@code RenderTypeHelper.getFallbackItemRenderType}
 * with culling, {@code getFoilBufferDirect}), drawn with vanilla {@code ItemRenderer#renderModelLists} (access widener).
 */
public final class StormbringerStaffRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {
    private static final ModelResourceLocation MODEL = ModelResourceLocation.inventory(StormbringerStaffModels.ITEM_ID);

    @Override
    public void render(ItemStack stack, ItemDisplayContext mode, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.getModelManager().getModel(MODEL) instanceof StormbringerBakedModel model)) {
            return;
        }
        ItemRenderer items = mc.getItemRenderer();
        VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buffers, Sheets.translucentCullBlockSheet(), true, stack.hasFoil());
        BakedModel view = model.view(mode);
        if (view != null) {
            items.renderModelLists(view, stack, light, overlay, pose, vc);
            return;
        }
        for (StormbringerBakedModel.Layer layer : model.layers()) {
            items.renderModelLists(layer.model(), stack, layer.light() < 0 ? light : brighter(light, layer.light()), overlay, pose, vc);
        }
        if (StormbringerStaffArcs.isHand(mode) && StormcallerClientConfig.crystalArcs()) {
            StormbringerStaffArcs.render(stack, mode, pose, buffers);
        }
    }

    private static int brighter(int a, int b) {
        return LightTexture.pack(Math.max(LightTexture.block(a), LightTexture.block(b)), Math.max(LightTexture.sky(a), LightTexture.sky(b)));
    }
}
