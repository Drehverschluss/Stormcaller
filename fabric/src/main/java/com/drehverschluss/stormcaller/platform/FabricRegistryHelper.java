package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.attribute.StormcallerAttributes;
import com.drehverschluss.stormcaller.platform.services.IRegistryHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.spell_engine.api.effect.CustomStatusEffect;

/**
 * Fabric registers right away: the registries are open during mod init (Fabric API freezes them afterwards).
 * {@link #onRegister} therefore runs its action at once; the order of the calls in {@code Stormcaller.init()} is the
 * order of registration (on Forge the order of the registry events).
 * <p>
 * Player attributes: vanilla builds the default attributes of all entity types ({@code DefaultAttributes}) during the
 * bootstrap, before any mod init runs. {@code mixin.fabric.PlayerAttributesMixin} therefore adds them at the end of
 * {@code Player#createAttributes()} and starts {@link StormcallerAttributes} there itself (Spell Power registers its
 * attributes during the bootstrap on Fabric too).
 */
public class FabricRegistryHelper implements IRegistryHelper {
    private static final List<Supplier<Attribute>> PLAYER_ATTRIBUTES = new ArrayList<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> Supplier<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory) {
        Registry<T> target = (Registry<T>) BuiltInRegistries.REGISTRY.get(registry.location());
        if (target == null) {
            throw new IllegalArgumentException("Stormcaller: unknown registry " + registry.location());
        }
        T value = Registry.register(target, id, factory.get());
        return () -> value;
    }

    @Override
    public void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action) {
        action.run();
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public void addPlayerAttribute(Supplier<Attribute> attribute) {
        synchronized (PLAYER_ATTRIBUTES) {
            if (!PLAYER_ATTRIBUTES.contains(attribute)) {
                PLAYER_ATTRIBUTES.add(attribute);
            }
        }
    }

    /**
     * A plain Spell Engine effect. The number of charges on the HUD icon comes from a mixin on the HUD
     * ({@code mixin.fabric.client.GuiEffectIconMixin}); Forge needs an own effect class for it ({@code MobEffect#initializeClient}).
     */
    @Override
    public MobEffect storedChargeEffect(MobEffectCategory category, int color) {
        return new CustomStatusEffect(category, color);
    }

    /**
     * Called by {@code PlayerAttributesMixin} at the end of {@code Player#createAttributes()}: makes sure the attributes
     * of Stormcaller exist and gives every player them (default value of the attribute).
     */
    public static void addPlayerAttributes(AttributeSupplier.Builder builder) {
        StormcallerAttributes.register();
        synchronized (PLAYER_ATTRIBUTES) {
            for (Supplier<Attribute> attribute : PLAYER_ATTRIBUTES) {
                builder.add(attribute.get());
            }
        }
    }
}
