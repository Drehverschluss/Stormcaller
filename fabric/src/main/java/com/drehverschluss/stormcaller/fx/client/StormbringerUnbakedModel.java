package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.Stormcaller;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

/**
 * The item model of the Stormbringer Staff on Fabric, like Forge's {@code separate_transforms} model: a base model for
 * all views and own models for single views (the flat icon for {@code gui}). The elements of the base model are baked in
 * layers by their {@code forge_data} light (normal elements, glowing crystal), see {@link StormbringerStaffModels.Data}.
 */
final class StormbringerUnbakedModel implements UnbakedModel {
    private static final ItemModelGenerator GENERATOR = new ItemModelGenerator();
    /** Parent name of the layer models: resolved to {@link #base} itself (no model file). */
    private static final ResourceLocation BASE_PARENT = Stormcaller.id("item/staff_stormbringer_fabric_base");
    private final StormbringerStaffModels.Data data;
    private final BlockModel base;
    private final Map<ItemDisplayContext, BlockModel> perspectives = new EnumMap<>(ItemDisplayContext.class);

    StormbringerUnbakedModel(StormbringerStaffModels.Data data) {
        this.data = data;
        this.base = BlockModel.fromString(data.base());
        data.perspectives().forEach((context, json) -> perspectives.put(context, BlockModel.fromString(json)));
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        Set<ResourceLocation> set = new LinkedHashSet<>(base.getDependencies());
        perspectives.values().forEach(model -> set.addAll(model.getDependencies()));
        return set;
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
        base.resolveParents(resolver);
        perspectives.values().forEach(model -> model.resolveParents(resolver));
    }

    @Nullable
    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state,
                           ResourceLocation location) {
        List<StormbringerBakedModel.Layer> layers = layers(baker, spriteGetter, state, location);
        BakedModel baseBaked = bake(base, baker, spriteGetter, state, location);
        Map<ItemDisplayContext, BakedModel> views = new EnumMap<>(ItemDisplayContext.class);
        perspectives.forEach((context, model) -> views.put(context, bake(model, baker, spriteGetter, state, location)));
        TextureAtlasSprite particle = data.particle() != null
                ? spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, data.particle()))
                : baseBaked.getParticleIcon();
        return new StormbringerBakedModel(baseBaked, layers, views, transforms(baseBaked, views), data.sideLit(), particle);
    }

    /**
     * The base model in layers by element light: one model per light value (normal elements first). Without light data, or
     * if the element count of the file does not match the loaded model, one layer with the whole base model.
     */
    private List<StormbringerBakedModel.Layer> layers(ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                                                      ModelState state, ResourceLocation location) {
        List<BlockElement> elements = base.getElements();
        int[] light = data.elementLight();
        if (light.length == 0 || light.length != elements.size()) {
            if (light.length != 0) {
                Stormcaller.LOGGER.warn("Stormcaller: Stormbringer Staff model has {} elements, the light data {}; no glowing layer",
                        elements.size(), light.length);
            }
            return List.of(new StormbringerBakedModel.Layer(bake(base, baker, spriteGetter, state, location), -1));
        }
        Map<Integer, List<BlockElement>> groups = new LinkedHashMap<>();
        groups.put(-1, new ArrayList<>());
        for (int i = 0; i < elements.size(); i++) {
            groups.computeIfAbsent(light[i], key -> new ArrayList<>()).add(elements.get(i));
        }
        List<StormbringerBakedModel.Layer> layers = new ArrayList<>();
        groups.forEach((packed, group) -> {
            if (group.isEmpty()) {
                return; // an empty element list would fall back to the parent's elements
            }
            // child of the base model with only these elements: textures, transforms, ambient occlusion and gui light
            // come from the base (and its parents)
            BlockModel part = new BlockModel(BASE_PARENT, group, Map.of(), null, null, ItemTransforms.NO_TRANSFORMS, List.of());
            part.resolveParents(id -> BASE_PARENT.equals(id) ? base : baker.getModel(id));
            layers.add(new StormbringerBakedModel.Layer(part.bake(baker, spriteGetter, state, location), packed));
        });
        return layers;
    }

    private static BakedModel bake(BlockModel model, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                                   ModelState state, ResourceLocation location) {
        if (model.getRootModel() == ModelBakery.GENERATION_MARKER) {
            // flat item model (item/generated), as ModelBakery does it
            return GENERATOR.generateBlockModel(spriteGetter, model).bake(baker, model, spriteGetter, state, location, false);
        }
        return model.bake(baker, spriteGetter, state, location);
    }

    /** Transforms of the base for every view, of the own model where a view has one (as separate_transforms does). */
    private static ItemTransforms transforms(BakedModel base, Map<ItemDisplayContext, BakedModel> views) {
        Function<ItemDisplayContext, ItemTransform> t = context -> (views.containsKey(context) ? views.get(context) : base)
                .getTransforms().getTransform(context);
        return new ItemTransforms(t.apply(ItemDisplayContext.THIRD_PERSON_LEFT_HAND), t.apply(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND),
                t.apply(ItemDisplayContext.FIRST_PERSON_LEFT_HAND), t.apply(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND),
                t.apply(ItemDisplayContext.HEAD), t.apply(ItemDisplayContext.GUI), t.apply(ItemDisplayContext.GROUND),
                t.apply(ItemDisplayContext.FIXED));
    }
}
