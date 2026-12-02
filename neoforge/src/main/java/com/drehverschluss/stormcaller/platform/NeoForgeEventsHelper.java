package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Every call adds one listener to the NeoForge game bus, at normal priority unless the method says otherwise. */
public class NeoForgeEventsHelper implements IEventsHelper {
    @Override
    public void onServerTickEnd(Consumer<MinecraftServer> listener) {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> listener.accept(event.getServer()));
    }

    @Override
    public void onServerAboutToStart(Consumer<MinecraftServer> listener) {
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> listener.accept(event.getServer()));
    }

    @Override
    public void onServerStopped(Consumer<MinecraftServer> listener) {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> listener.accept(event.getServer()));
    }

    @Override
    public void onPlayerLoggedIn(Consumer<ServerPlayer> listener, boolean late) {
        NeoForge.EVENT_BUS.addListener(late ? EventPriority.LOW : EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onPlayerLoggedOut(Consumer<ServerPlayer> listener) {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onPlayerChangedDimension(Consumer<ServerPlayer> listener) {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerChangedDimensionEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onPlayerTickEnd(Consumer<ServerPlayer> listener) {
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                listener.accept(player);
            }
        });
    }

    @Override
    public void onDatapackReloaded(Consumer<MinecraftServer> listener, boolean late) {
        // OnDatapackSyncEvent without a player: /reload (with a player: login)
        NeoForge.EVENT_BUS.addListener(late ? EventPriority.LOW : EventPriority.NORMAL, false, OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                listener.accept(event.getPlayerList().getServer());
            }
        });
    }

    @Override
    public void onDatapackReloadedEarly(Consumer<MinecraftServer> listener) {
        // before Pufferfish's Skills, which reads its skills in the same event at normal priority
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                listener.accept(event.getPlayerList().getServer());
            }
        });
    }

    @Override
    public void onLivingDeath(BiConsumer<LivingEntity, DamageSource> listener) {
        NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, event -> listener.accept(event.getEntity(), event.getSource()));
    }

    @Override
    public void onLivingDamaged(LivingDamaged listener) {
        NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class,
                event -> listener.accept(event.getEntity(), event.getSource(), event.getNewDamage()));
    }

    @Override
    public void onIncomingDamage(IncomingDamage modifier) {
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, event -> {
            float amount = event.getAmount();
            float changed = modifier.modify(event.getEntity(), event.getSource(), amount);
            if (changed != amount) {
                event.setAmount(changed);
            }
        });
    }

    @Override
    public void addVillagerTrade(ResourceLocation profession, int level, VillagerTrades.ItemListing listing) {
        NeoForge.EVENT_BUS.addListener(VillagerTradesEvent.class, event -> {
            if (!profession.equals(BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()))) {
                return;
            }
            List<VillagerTrades.ItemListing> pool = event.getTrades().get(level);
            if (pool != null) {
                pool.add(listing);
            }
        });
    }

    @Override
    public void onItemAttributeModifiers(ItemAttributeHook hook) {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ItemAttributeModifierEvent.class,
                event -> hook.modify(event.getItemStack(), new ItemAttributeEditor() {
                    @Override
                    public List<ItemAttributeModifiers.Entry> modifiers() {
                        return event.getModifiers();
                    }

                    @Override
                    public void addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
                        event.addModifier(attribute, modifier, slot);
                    }

                    @Override
                    public void clearModifiers() {
                        event.clearModifiers();
                    }
                }));
    }
}
