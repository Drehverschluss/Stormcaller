package com.drehverschluss.stormcaller.platform.services;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerTrades;

/**
 * Server side game events that common code listens to. Every call adds one listener; listeners of the same event run
 * in the order they were added (Forge: listeners of the same priority). The places are those of the Forge 1.20.1
 * events; on Fabric mixins hook into the same places.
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
     * @param late after the normal listeners of other mods (Forge: priority LOW)
     */
    void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late);

    void onPlayerLoggedOut(Consumer<ServerPlayer> listener);

    void onPlayerChangedDimension(Consumer<ServerPlayer> listener);

    /** End of the tick of every server player. */
    void onPlayerTickEnd(Consumer<ServerPlayer> listener);

    /**
     * The data packs were reloaded ({@code /reload}), not at login.
     *
     * @param late after the normal listeners of other mods (Pufferfish's Skills reloads its skills there; Forge:
     *             priority LOW of {@code OnDatapackSyncEvent})
     */
    void onDatapackReloaded(Consumer<MinecraftServer> listener, boolean late);

    /**
     * The data packs were reloaded ({@code /reload}), before the listeners of all other mods (Forge: priority HIGHEST
     * of {@code OnDatapackSyncEvent}). Pufferfish's Skills reads its skills in the same event with normal priority and
     * Stormcaller loads after it, so values it needs must be read here.
     */
    void onDatapackReloadedEarly(Consumer<MinecraftServer> listener);

    /** A living entity dies (head of {@code die}, before its drops). */
    void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener);

    /**
     * Changes incoming damage before armor, enchantments and absorption ({@code actuallyHurt}, right after the
     * invulnerability check; Forge: {@code LivingHurtEvent}, normal priority). Not called for cancelled damage.
     */
    void onLivingHurt(LivingHurt modifier);

    /**
     * Damage is about to be taken from the health, after armor and absorption ({@code damage} may be 0). Runs after the
     * listeners of other mods (Forge: {@code LivingDamageEvent}, priority LOWEST). Not called for cancelled damage.
     */
    void onLivingDamage(LivingDamage listener);

    /** Adds an offer to the trade pool of a villager profession at a level (1 to 5), on every reload of the trades. */
    void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing);

    @FunctionalInterface
    interface LivingHurt {
        /** @return the new amount (the same value: no change) */
        float modify(LivingEntity target, DamageSource source, float amount);
    }

    @FunctionalInterface
    interface LivingDamage {
        void accept(LivingEntity target, DamageSource source, float damage);
    }
}
