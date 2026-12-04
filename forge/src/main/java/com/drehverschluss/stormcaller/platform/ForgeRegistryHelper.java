package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IRegistryHelper;
import com.drehverschluss.stormcaller.shock.StoredChargeEffect;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegisterEvent;

/**
 * {@link #register}: one {@link DeferredRegister} per registry and namespace, attached to the mod bus when it is made
 * (so the order of the registry listeners follows the order of the first calls). {@link #onRegister}: a
 * {@link RegisterEvent} listener filtered by registry. The suppliers are Forge {@code RegistryObject}s.
 */
public class ForgeRegistryHelper implements IRegistryHelper {
    private final Map<String, DeferredRegister<?>> registers = new HashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> Supplier<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory) {
        String key = registry.location() + "|" + id.getNamespace();
        DeferredRegister<T> deferred = (DeferredRegister<T>) registers.computeIfAbsent(key, k -> {
            DeferredRegister<T> created = DeferredRegister.create(registry, id.getNamespace());
            created.register(ForgeMod.modBus());
            return created;
        });
        return deferred.register(id.getPath(), factory);
    }

    @Override
    public void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action) {
        ForgeMod.modBus().addListener(EventPriority.NORMAL, false, RegisterEvent.class, event -> {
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
    public void addPlayerAttribute(Supplier<Attribute> attribute) {
        ForgeMod.modBus().addListener(EventPriority.NORMAL, false, EntityAttributeModificationEvent.class, event -> {
            if (!event.has(EntityType.PLAYER, attribute.get())) {
                event.add(EntityType.PLAYER, attribute.get());
            }
        });
    }

    @Override
    public MobEffect storedChargeEffect(MobEffectCategory category, int color) {
        return new StoredChargeEffect(category, color);
    }
}
