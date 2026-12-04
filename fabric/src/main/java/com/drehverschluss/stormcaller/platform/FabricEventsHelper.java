package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;

/**
 * Server events on Fabric. Where Fabric API has a matching event, every call registers one listener there (same order as
 * the calls). Events without a Fabric counterpart are kept in lists that the mixins of {@code stormcaller.fabric.mixins.json}
 * work through at the place where Forge 1.20.1 fires its event (phase MB4, part B):
 * <ul>
 *     <li>hurt ({@code LivingHurtEvent}): {@code LivingEntity#actuallyHurt} and {@code Player#actuallyHurt}, before armor;</li>
 *     <li>damage ({@code LivingDamageEvent}): the same methods, after armor and absorption, before the health drops;</li>
 *     <li>death ({@code LivingDeathEvent}): start of {@code die};</li>
 *     <li>player tick ({@code PlayerTickEvent} END): end of {@code Player#tick}.</li>
 * </ul>
 * Forge priorities become event phases: {@link #EARLY} runs before the default phase of all mods (Forge HIGHEST, and
 * "about to start", which Forge fires before the "starting" event that Pufferfish's Skills uses), {@link #LATE} after it
 * (Forge LOW: after Pufferfish's Skills).
 */
public class FabricEventsHelper implements IEventsHelper {
    static final ResourceLocation EARLY = FabricPlatformHelper.EARLY;
    static final ResourceLocation LATE = Stormcaller.id("late");

    private static final List<LivingHurt> LIVING_HURT = new CopyOnWriteArrayList<>();
    private static final List<LivingDamage> LIVING_DAMAGE = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<LivingEntity, DamageSource>> LIVING_DEATH = new CopyOnWriteArrayList<>();
    private static final List<Consumer<ServerPlayer>> PLAYER_TICK = new CopyOnWriteArrayList<>();
    private static final List<Trade> TRADES = new CopyOnWriteArrayList<>();
    private static boolean tradesAdded;

    static {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.addPhaseOrdering(EARLY, Event.DEFAULT_PHASE);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.addPhaseOrdering(Event.DEFAULT_PHASE, LATE);
        ServerPlayConnectionEvents.JOIN.addPhaseOrdering(Event.DEFAULT_PHASE, LATE);
        // all mods are started now (Wizards registers its merchant after Stormcaller, see StormcallerFabric)
        ServerLifecycleEvents.SERVER_STARTING.register(EARLY, server -> addTrades());
    }

    @Override
    public void onServerTickEnd(Consumer<MinecraftServer> listener) {
        ServerTickEvents.END_SERVER_TICK.register(listener::accept);
    }

    @Override
    public void onServerAboutToStart(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.SERVER_STARTING.register(EARLY, listener::accept);
    }

    @Override
    public void onServerStopped(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.SERVER_STOPPED.register(listener::accept);
    }

    @Override
    public void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late) {
        ServerPlayConnectionEvents.JOIN.register(late ? LATE : Event.DEFAULT_PHASE,
                (handler, sender, server) -> listener.accept(handler.getPlayer()));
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
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(late ? LATE : Event.DEFAULT_PHASE, (server, resources, success) -> {
            if (success) {
                listener.accept(server);
            }
        });
    }

    @Override
    public void onDatapackReloadedEarly(Consumer<MinecraftServer> listener) {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(EARLY, (server, resources, success) -> {
            if (success) {
                listener.accept(server);
            }
        });
    }

    @Override
    public void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener) {
        LIVING_DEATH.add(listener);
    }

    @Override
    public void onLivingHurt(LivingHurt modifier) {
        LIVING_HURT.add(modifier);
    }

    @Override
    public void onLivingDamage(LivingDamage listener) {
        LIVING_DAMAGE.add(listener);
    }

    @Override
    public void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {
        TRADES.add(new Trade(profession, level, listing));
    }

    // ------------------------------------------------------------------------------------------------ called by the mixins

    /** {@code actuallyHurt}, before armor (Forge: {@code LivingHurtEvent}). */
    public static float livingHurt(LivingEntity target, DamageSource source, float amount) {
        for (LivingHurt modifier : LIVING_HURT) {
            amount = modifier.modify(target, source, amount);
        }
        return amount;
    }

    /** {@code actuallyHurt}, after armor and absorption, before the health drops (Forge: {@code LivingDamageEvent}). */
    public static void livingDamage(LivingEntity target, DamageSource source, float damage) {
        for (LivingDamage listener : LIVING_DAMAGE) {
            listener.accept(target, source, damage);
        }
    }

    /** Start of {@code die}. */
    public static void livingDeath(LivingEntity entity, DamageSource source) {
        for (BiConsumer<LivingEntity, DamageSource> listener : LIVING_DEATH) {
            listener.accept(entity, source);
        }
    }

    /** End of {@code Player#tick} of a server player. */
    public static void playerTickEnd(ServerPlayer player) {
        for (Consumer<ServerPlayer> listener : PLAYER_TICK) {
            listener.accept(player);
        }
    }

    /** Once, at the first server start: the offers go into Fabric's trade lists behind the ones of the profession's mod. */
    private static synchronized void addTrades() {
        if (tradesAdded) {
            return;
        }
        tradesAdded = true;
        for (Trade trade : TRADES) {
            VillagerProfession profession = BuiltInRegistries.VILLAGER_PROFESSION.getOptional(trade.profession()).orElse(null);
            if (profession == null) {
                continue;
            }
            TradeOfferHelper.registerVillagerOffers(profession, trade.level(), offers -> offers.add(trade.listing()));
        }
    }

    private record Trade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {}
}
