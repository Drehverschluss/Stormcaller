package com.drehverschluss.stormcaller.platform.services;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;

import java.util.function.Supplier;

/** Registration of game objects. */
public interface IRegistryHelper {
    /**
     * Registers an object and returns its holder right away (the value is there once the registry is filled).
     * NeoForge: a {@code DeferredRegister} per registry, attached to the mod bus on first use.
     */
    <T> Holder<T> register(ResourceKey<? extends Registry<T>> registry, ResourceLocation id, Supplier<? extends T> factory);

    /**
     * Runs an action at the time objects of that registry are registered (there it may call {@link
     * net.minecraft.core.Registry#register}). Actions of the same registry run in the order they were added.
     */
    void onRegister(ResourceKey<? extends Registry<?>> registry, Runnable action);

    /** A builder for a creative tab (Vanilla only has the variant with row and column). */
    CreativeModeTab.Builder creativeTabBuilder();

    /** Gives every player this attribute (default value of the attribute). */
    void addPlayerAttribute(Holder<Attribute> attribute);
}
