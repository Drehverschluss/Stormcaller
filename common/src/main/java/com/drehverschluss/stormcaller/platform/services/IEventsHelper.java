package com.drehverschluss.stormcaller.platform.services;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Server side game events that common code listens to. Every call adds one listener; listeners of the same event run
 * in the order they were added (like NeoForge listeners of the same priority).
 */
public interface IEventsHelper {
    /** End of every server tick. */
    void onServerTickEnd(Consumer<MinecraftServer> listener);

    /** Before the worlds load, the registries of the server (data packs) are there. Fabric: SERVER_STARTING. */
    void onServerAboutToStart(Consumer<MinecraftServer> listener);

    void onServerStopped(Consumer<MinecraftServer> listener);

    /**
     * A player joined the server.
     *
     * @param late after the normal listeners of other mods (NeoForge: priority LOW)
     */
    void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late);

    void onPlayerLoggedOut(Consumer<ServerPlayer> listener);

    void onPlayerChangedDimension(Consumer<ServerPlayer> listener);

    /** End of the tick of every server player. */
    void onPlayerTickEnd(Consumer<ServerPlayer> listener);

    /**
     * The data packs were reloaded ({@code /reload}), not at login.
     *
     * @param late after the normal listeners of other mods (Pufferfish's Skills reloads its skills there)
     */
    void onDatapackReloaded(Consumer<MinecraftServer> listener, boolean late);

    /**
     * The data packs were reloaded ({@code /reload}), before the listeners of all other mods (NeoForge: priority
     * HIGHEST). Pufferfish's Skills reads its skills in the same event with normal priority and Stormcaller loads after
     * it, so values it needs must be read here.
     */
    void onDatapackReloadedEarly(Consumer<MinecraftServer> listener);

    /** A living entity dies (before its drops). */
    void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener);

    /** Damage was dealt to a living entity, after armor and absorption ({@code damage} may be 0). */
    void onLivingDamaged(LivingDamaged listener);

    /** Changes incoming damage before shields, armor, enchantments and absorption. */
    void onIncomingDamage(IncomingDamage modifier);

    /** Adds an offer to the trade pool of a villager profession at a level (1 to 5), on every reload of the trades. */
    void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing);

    /**
     * Changes the attribute modifiers of item stacks whenever they are read (tooltip, equipping). Runs before the
     * listeners of other mods (NeoForge: priority HIGHEST).
     */
    void onItemAttributeModifiers(ItemAttributeHook hook);

    @FunctionalInterface
    interface LivingDamaged {
        void accept(LivingEntity target, DamageSource source, float damage);
    }

    @FunctionalInterface
    interface IncomingDamage {
        /** @return the new amount (the same value: no change) */
        float modify(LivingEntity target, DamageSource source, float amount);
    }

    @FunctionalInterface
    interface ItemAttributeHook {
        void modify(ItemStack stack, ItemAttributeEditor modifiers);
    }

    /** The modifier list of one stack while an {@link ItemAttributeHook} runs. */
    interface ItemAttributeEditor {
        /** The current entries, read only. */
        List<ItemAttributeModifiers.Entry> modifiers();

        void addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot);

        void clearModifiers();
    }
}
