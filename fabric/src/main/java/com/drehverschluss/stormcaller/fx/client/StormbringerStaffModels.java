package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.Stormcaller;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

/**
 * Stormbringer Staff on Fabric: the item model {@code staff_stormbringer.json} as on Forge 1.20.1.
 * <p>
 * The model uses two things of Forge that Fabric does not read: the loader {@code forge:separate_transforms} (flat icon in
 * the inventory, 3D model everywhere else, each with its own transforms) and {@code forge_data} (light 15 on the crystal
 * elements of {@code staff_stormbringer_in_hand.json}). This plugin reads both from the very files the game uses (also when
 * a resource pack replaces them) and builds the same model ({@link StormbringerUnbakedModel}); the crystal is drawn as its
 * own layer with that light by {@link StormbringerStaffRenderer}, which also adds the arcs in the hand. No second model
 * file: the JSON stays the one of both loaders. If a resource pack ships a plain vanilla model instead (no Forge loader),
 * that model is used as it is.
 * <p>
 * Fabric API 0.92 loads item models once under {@code stormcaller:staff_stormbringer#inventory} and stores the result under
 * that name and under {@code stormcaller:item/staff_stormbringer} (ModelLoadingEventDispatcher#loadItemModel).
 */
public final class StormbringerStaffModels {
    static final ResourceLocation ITEM_ID = Stormcaller.id("staff_stormbringer");
    /** The item model as the model loader names it. */
    static final ModelResourceLocation ITEM_MODEL = new ModelResourceLocation(ITEM_ID, "inventory");
    /** The item model file. */
    private static final ResourceLocation ITEM_MODEL_FILE = Stormcaller.id("item/staff_stormbringer");
    private static final String SEPARATE_TRANSFORMS = "forge:separate_transforms";
    private static final int MAX_PARENTS = 8;

    private StormbringerStaffModels() {}

    public static void register() {
        PreparableModelLoadingPlugin.register(StormbringerStaffModels::load, (data, context) -> {
            if (data == null) {
                return;
            }
            context.modifyModelOnLoad().register((model, ctx) ->
                    ITEM_MODEL.equals(ctx.id()) ? new StormbringerUnbakedModel(data) : model);
        });
        BuiltinItemRendererRegistry.INSTANCE.register(BuiltInRegistries.ITEM.get(ITEM_ID), new StormbringerStaffRenderer());
    }

    /**
     * What the plugin reads from the JSON files.
     *
     * @param base         JSON of the base model (all views without an own model)
     * @param perspectives JSON of the models of single views ({@code gui} here)
     * @param sideLit      {@code gui_light} of the item model ({@code front} = false)
     * @param particle     particle texture of the item model, or null
     * @param elementLight light of each element of the model with the elements, packed like {@link LightTexture#pack}
     *                     ({@code -1}: no own light), in file order; empty if none of them has {@code forge_data}
     */
    record Data(String base, Map<ItemDisplayContext, String> perspectives, boolean sideLit, @Nullable ResourceLocation particle,
                int[] elementLight) {}

    private static CompletableFuture<Data> load(ResourceManager manager, Executor executor) {
        return CompletableFuture.supplyAsync(() -> read(manager), executor);
    }

    @Nullable
    private static Data read(ResourceManager manager) {
        JsonObject item = json(manager, ITEM_MODEL_FILE);
        if (item == null || !item.has("loader") || !SEPARATE_TRANSFORMS.equals(item.get("loader").getAsString())
                || !item.has("base")) {
            return null; // a vanilla model (e.g. from a resource pack): nothing to do
        }
        JsonObject base = item.getAsJsonObject("base");
        Map<ItemDisplayContext, String> perspectives = new EnumMap<>(ItemDisplayContext.class);
        if (item.has("perspectives")) {
            for (Map.Entry<String, JsonElement> entry : item.getAsJsonObject("perspectives").entrySet()) {
                for (ItemDisplayContext context : ItemDisplayContext.values()) {
                    if (context.getSerializedName().equals(entry.getKey())) {
                        perspectives.put(context, entry.getValue().toString());
                    }
                }
            }
        }
        boolean sideLit = !item.has("gui_light") || !"front".equals(item.get("gui_light").getAsString());
        ResourceLocation particle = null;
        if (item.has("textures") && item.getAsJsonObject("textures").has("particle")) {
            particle = ResourceLocation.tryParse(item.getAsJsonObject("textures").get("particle").getAsString());
        }
        return new Data(base.toString(), perspectives, sideLit, particle, elementLight(manager, base));
    }

    /** forge_data light of the elements, from the first model in the parent chain of the base that has elements. */
    private static int[] elementLight(ResourceManager manager, JsonObject model) {
        for (int i = 0; i < MAX_PARENTS && model != null; i++) {
            if (model.has("elements")) {
                List<Integer> lights = new ArrayList<>();
                boolean any = false;
                for (JsonElement element : model.getAsJsonArray("elements")) {
                    int light = light(element.getAsJsonObject());
                    any |= light >= 0;
                    lights.add(light);
                }
                return any ? lights.stream().mapToInt(Integer::intValue).toArray() : new int[0];
            }
            if (!model.has("parent")) {
                break;
            }
            ResourceLocation parent = ResourceLocation.tryParse(model.get("parent").getAsString());
            model = parent == null ? null : json(manager, parent);
        }
        return new int[0];
    }

    private static int light(JsonObject element) {
        if (!element.has("forge_data")) {
            return -1;
        }
        JsonObject data = element.getAsJsonObject("forge_data");
        int block = data.has("block_light") ? data.get("block_light").getAsInt() : 0;
        int sky = data.has("sky_light") ? data.get("sky_light").getAsInt() : 0;
        return block == 0 && sky == 0 ? -1 : LightTexture.pack(block, sky);
    }

    @Nullable
    private static JsonObject json(ResourceManager manager, ResourceLocation model) {
        ResourceLocation file = model.withPath(path -> "models/" + path + ".json");
        Optional<Resource> resource = manager.getResource(file);
        if (resource.isEmpty()) {
            return null;
        }
        try (Reader reader = resource.get().openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            Stormcaller.LOGGER.warn("Stormcaller: could not read model {} ({})", file, e.toString());
            return null;
        }
    }
}
