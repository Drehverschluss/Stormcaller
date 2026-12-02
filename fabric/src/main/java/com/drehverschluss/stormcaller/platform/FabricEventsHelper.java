package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerTrades;

/**
 * Server events on Fabric. Where Fabric API has a matching event, every call registers one listener there (same order
 * as the calls). Events without a Fabric counterpart are kept in lists that mixins of {@code stormcaller.fabric.mixins.json}
 * work through.
 * <p>
 * ML4 part A (first state, enough for the server start): the Fabric API events. Not wired yet, follows in part B:
 * incoming damage, item attributes, villager trades, player tick, the {@code late}/{@code early} phases and the exact
 * points of death and damage.
 */
public class FabricEventsHelper implements IEventsHelper {
    static final List<IncomingDamage> INCOMING_DAMAGE = new CopyOnWriteArrayList<>();
    static final List<ItemAttributeHook> ITEM_ATTRIBUTES = new CopyOnWriteArrayList<>();
    static final List<Consumer<ServerPlayer>> PLAYER_TICK = new CopyOnWriteArrayList<>();
    static final List<Trade> TRADES = new CopyOnWriteArrayList<>();

    @Override
    public void onServerTickEnd(Consumer<MinecraftServer> listener) {
        ServerTickEvents.END_SERVER_TICK.register(listener::accept);
    }

    @Override
    public void onServerAboutToStart(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.SERVER_STARTING.register(listener::accept);
    }

    @Override
    public void onServerStopped(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.SERVER_STOPPED.register(listener::accept);
    }

    @Override
    public void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> listener.accept(handler.getPlayer()));
    }

    @Override
    public void onPlayerLoggedOut(Consumer<ServerPlayer> listener) {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> listener.accept(handler.getPlayer()));
    }

    @Override
    public void onPlayerChangedDimension(Consumer<ServerPlayer> listener) {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> listener.accept(player));
    }

    @Override
    public void onPlayerTickEnd(Consumer<ServerPlayer> listener) {
        PLAYER_TICK.add(listener);
    }

    @Override
    public void onDatapackReloaded(Consumer<MinecraftServer> listener, boolean late) {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> listener.accept(server));
    }

    @Override
    public void onDatapackReloadedEarly(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> listener.accept(server));
    }

    @Override
    public void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener) {
        ServerLivingEntityEvents.AFTER_DEATH.register(listener::accept);
    }

    @Override
    public void onLivingDamaged(LivingDamaged listener) {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) ->
                listener.accept(entity, source, damageTaken));
    }

    @Override
    public void onIncomingDamage(IncomingDamage modifier) {
        INCOMING_DAMAGE.add(modifier);
    }

    @Override
    public void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {
        TRADES.add(new Trade(profession, level, listing));
    }

    @Override
    public void onItemAttributeModifiers(ItemAttributeHook hook) {
        ITEM_ATTRIBUTES.add(hook);
    }

    record Trade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {}
}
