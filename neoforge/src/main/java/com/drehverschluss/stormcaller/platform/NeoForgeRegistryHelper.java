package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IRegistryHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * {@link #register}: one {@link DeferredRegister} per registry and namespace, attached to the mod bus when it is made
 * (so the order of the registry listeners follows the order of the first calls). {@link #onRegister}: a
 * {@link RegisterEvent} listener filtered by registry.
 */
public class NeoForgeRegistryHelper implements IRegistryHelper {
    private final Map<String, DeferredRegister<?>> registers = new HashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> Holder<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory) {
        String key = registry.location() + "|" + id.getNamespace();
        DeferredRegister<T> deferred = (DeferredRegister<T>) registers.computeIfAbsent(key, k -> {
            DeferredRegister<T> created = DeferredRegister.create(registry, id.getNamespace());
            created.register(NeoForgeMod.modBus());
            return created;
        });
        return deferred.register(id.getPath(), factory);
    }

    @Override
    public void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action) {
        NeoForgeMod.modBus().addListener(RegisterEvent.class, event -> {
            if (event.getRegistryKey().equals(registry)) {
                action.run();
            }
        });
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public void addPlayerAttribute(Holder<Attribute> attribute) {
        NeoForgeMod.modBus().addListener(EntityAttributeModificationEvent.class, event -> {
            if (!event.has(EntityType.PLAYER, attribute)) {
                event.add(EntityType.PLAYER, attribute);
            }
        });
    }
}
