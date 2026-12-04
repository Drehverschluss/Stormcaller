package com.drehverschluss.stormcaller.platform.services;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;

/** Registration of game objects. */
public interface IRegistryHelper {
    /**
     * Registers an object and returns a supplier of it right away (the value is there once the registry is filled).
     * Forge: a {@code DeferredRegister} per registry, attached to the mod bus when it is made, so the order of the
     * registry listeners follows the order of the first calls. Fabric: registered right away.
     */
    <T> Supplier<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory);

    /**
     * Runs an action at the time objects of that registry are registered (there it may call {@link
     * net.minecraft.core.Registry#register}). Actions of the same registry run in the order they were added. Forge:
     * {@code RegisterEvent} (the registries are frozen outside of it); Fabric: right away.
     */
    void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action);

    /** A builder for a creative tab (Vanilla only has the variant with row and column). */
    CreativeModeTab.Builder creativeTabBuilder();

    /** Gives every player this attribute (default value of the attribute). */
    void addPlayerAttribute(Supplier<Attribute> attribute);

    /**
     * The effect "Stored Charge" (a Spell Engine {@code CustomStatusEffect}), with the number of charges on its HUD icon.
     * Forge 1.20.1 asks the effect itself for its client extension ({@code MobEffect#initializeClient}), so the effect
     * class comes from the forge module; Fabric draws the number from a mixin on the HUD.
     */
    MobEffect storedChargeEffect(MobEffectCategory category, int color);
}
