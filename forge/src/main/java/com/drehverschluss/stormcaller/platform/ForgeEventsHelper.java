package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Listeners on the Forge event bus, normal priority unless the method says otherwise, never for cancelled events. */
public class ForgeEventsHelper implements IEventsHelper {
    @Override
    public void onServerTickEnd(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ServerTickEvent.class, event -> {
            if (event.phase == TickEvent.Phase.END) {
                listener.accept(event.getServer());
            }
        });
    }

    @Override
    public void onServerAboutToStart(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ServerAboutToStartEvent.class,
                event -> listener.accept(event.getServer()));
    }

    @Override
    public void onServerStopped(Consumer<MinecraftServer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ServerStoppedEvent.class,
                event -> listener.accept(event.getServer()));
    }

    @Override
    public void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late) {
        MinecraftForge.EVENT_BUS.addListener(late ? EventPriority.LOW : EventPriority.NORMAL, false,
                PlayerEvent.PlayerLoggedInEvent.class, event -> {
                    if (event.getEntity() instanceof ServerPlayer player) {
                        listener.accept(player);
                    }
                });
    }

    @Override
    public void onPlayerLoggedOut(Consumer<ServerPlayer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onPlayerChangedDimension(Consumer<ServerPlayer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerChangedDimensionEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onPlayerTickEnd(Consumer<ServerPlayer> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.PlayerTickEvent.class, event -> {
            if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onDatapackReloaded(Consumer<MinecraftServer> listener, boolean late) {
        // OnDatapackSyncEvent without a player: /reload (with a player: login)
        MinecraftForge.EVENT_BUS.addListener(late ? EventPriority.LOW : EventPriority.NORMAL, false, OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                listener.accept(event.getPlayerList().getServer());
            }
        });
    }

    @Override
    public void onDatapackReloadedEarly(Consumer<MinecraftServer> listener) {
        // before Pufferfish's Skills, which reads its skills in the same event at normal priority
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                listener.accept(event.getPlayerList().getServer());
            }
        });
    }

    @Override
    public void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, LivingDeathEvent.class,
                event -> listener.accept(event.getEntity(), event.getSource()));
    }

    @Override
    public void onLivingHurt(LivingHurt modifier) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, LivingHurtEvent.class, event -> {
            float amount = event.getAmount();
            float changed = modifier.modify(event.getEntity(), event.getSource(), amount);
            if (changed != amount) {
                event.setAmount(changed);
            }
        });
    }

    @Override
    public void onLivingDamage(LivingDamage listener) {
        // Forge 1.20.1: LivingDamageEvent comes right before the health drops; LOWEST so other mods have changed or
        // cancelled it already
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDamageEvent.class,
                event -> listener.accept(event.getEntity(), event.getSource(), event.getAmount()));
    }

    @Override
    public void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, VillagerTradesEvent.class, event -> {
            if (!profession.equals(BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()))) {
                return;
            }
            List<VillagerTrades.ItemListing> pool = event.getTrades().get(level);
            if (pool != null) {
                pool.add(listing);
            }
        });
    }
}
