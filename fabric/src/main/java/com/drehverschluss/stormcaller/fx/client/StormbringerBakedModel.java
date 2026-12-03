package com.drehverschluss.stormcaller.fx.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Baked Stormbringer Staff item model on Fabric. Always a "custom renderer" model, so that Minecraft hands every view to
 * {@link StormbringerStaffRenderer} (after applying {@link #getTransforms()}, which are already the right ones per view):
 * the renderer draws the own model of a view ({@link #view}) or the layers of the base model with their light, and the
 * crystal arcs in the hand.
 */
final class StormbringerBakedModel implements BakedModel {
    /** One part of the base model; {@code light} = packed light of its elements, -1 = the light of the scene. */
    record Layer(BakedModel model, int light) {}

    private final BakedModel base;
    private final List<Layer> layers;
    private final Map<ItemDisplayContext, BakedModel> views;
    private final ItemTransforms transforms;
    private final boolean sideLit;
    private final TextureAtlasSprite particle;

    StormbringerBakedModel(BakedModel base, List<Layer> layers, Map<ItemDisplayContext, BakedModel> views, ItemTransforms transforms,
                           boolean sideLit, TextureAtlasSprite particle) {
        this.base = base;
        this.layers = List.copyOf(layers);
        this.views = Map.copyOf(views);
        this.transforms = transforms;
        this.sideLit = sideLit;
        this.particle = particle;
    }

    /** The own model of a view (e.g. the flat icon in the GUI), or null: the layers of the base model. */
    @Nullable
    BakedModel view(ItemDisplayContext context) {
        return views.get(context);
    }

    List<Layer> layers() {
        return layers;
    }

    /** All quads of the base model (only for callers that read quads themselves; the item renderer draws the layers). */
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, RandomSource random) {
        if (layers.size() == 1) {
            return layers.get(0).model().getQuads(state, direction, random);
        }
        List<BakedQuad> quads = new ArrayList<>();
        for (Layer layer : layers) {
            quads.addAll(layer.model().getQuads(state, direction, random));
        }
        return quads;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return base.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return base.isGui3d();
    }

    /** {@code gui_light} of the item model (NeoForge takes it from there too). */
    @Override
    public boolean usesBlockLight() {
        return sideLit;
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
