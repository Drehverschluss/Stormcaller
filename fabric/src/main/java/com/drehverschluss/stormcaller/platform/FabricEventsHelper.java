package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IEventsHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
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
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Server events on Fabric. Where Fabric API has a matching event, every call registers one listener there (same order as
 * the calls). Events without a Fabric counterpart are kept in lists that the mixins of {@code stormcaller.fabric.mixins.json}
 * work through at the place where NeoForge fires its event:
 * <ul>
 *     <li>incoming damage: {@code LivingEntity#hurt} before {@code isSleeping()} ({@code LivingEntityEventsMixin});</li>
 *     <li>damage taken: end of {@code actuallyHurt}, value after armor, enchantments and absorption, also for a killing
 *     blow ({@code LivingEntityEventsMixin}, {@code PlayerEventsMixin});</li>
 *     <li>death: start of {@code die} ({@code LivingEntityEventsMixin}, {@code ServerPlayerEventsMixin});</li>
 *     <li>player tick: end of {@code Player#tick} ({@code PlayerEventsMixin});</li>
 *     <li>item attributes: {@code ItemStack#forEachModifier} ({@code ItemStackModifiersMixin}).</li>
 * </ul>
 * NeoForge priorities become event phases: {@link #EARLY} runs before the default phase of all mods (NeoForge HIGHEST, and
 * "about to start", which NeoForge fires before the "starting" event that Pufferfish's Skills uses), {@link #LATE} after
 * it (NeoForge LOW: after Pufferfish's Skills, which loads in the default phase on Fabric).
 */
public class FabricEventsHelper implements IEventsHelper {
    static final ResourceLocation EARLY = FabricPlatformHelper.EARLY;
    static final ResourceLocation LATE = Stormcaller.id("late");

    private static final List<IncomingDamage> INCOMING_DAMAGE = new CopyOnWriteArrayList<>();
    private static final List<LivingDamaged> LIVING_DAMAGED = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<LivingEntity, DamageSource>> LIVING_DEATH = new CopyOnWriteArrayList<>();
    private static final List<ItemAttributeHook> ITEM_ATTRIBUTES = new CopyOnWriteArrayList<>();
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
    public void onLivingDamaged(LivingDamaged listener) {
        LIVING_DAMAGED.add(listener);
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

    // ------------------------------------------------------------------------------------------------ called by the mixins

    /** {@code LivingEntity#hurt}, after the early checks (invulnerable, client, dead, fire resistance). */
    public static float incomingDamage(LivingEntity target, DamageSource source, float amount) {
        for (IncomingDamage modifier : INCOMING_DAMAGE) {
            amount = modifier.modify(target, source, amount);
        }
        return amount;
    }

    /** End of {@code actuallyHurt} (not when the target was invulnerable), damage after armor and absorption. */
    public static void livingDamaged(LivingEntity target, DamageSource source, float damage) {
        for (LivingDamaged listener : LIVING_DAMAGED) {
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

    /**
     * The modifiers a stack really has, like NeoForge's {@code IItemStackExtension#getAttributeModifiers}: the component, or
     * the defaults of the item when the component is empty, changed by the hooks.
     *
     * @param component the {@code attribute_modifiers} component of the stack (empty when it has none)
     */
    @SuppressWarnings("deprecation") // Item#getDefaultAttributeModifiers: vanilla marks it, but forEachModifier reads it the same way
    public static ItemAttributeModifiers itemAttributes(ItemStack stack, ItemAttributeModifiers component) {
        if (ITEM_ATTRIBUTES.isEmpty()) {
            return component;
        }
        ItemAttributeModifiers base = component.modifiers().isEmpty() ? stack.getItem().getDefaultAttributeModifiers() : component;
        Editor editor = new Editor(base);
        for (ItemAttributeHook hook : ITEM_ATTRIBUTES) {
            hook.modify(stack, editor);
        }
        return editor.build();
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

    /** Same rules as the builder of NeoForge's {@code ItemAttributeModifierEvent}: one entry per attribute and modifier id. */
    private static final class Editor implements ItemAttributeEditor {
        private final ItemAttributeModifiers base;
        private List<ItemAttributeModifiers.Entry> entries;
        private Map<Key, ItemAttributeModifiers.Entry> byKey;

        Editor(ItemAttributeModifiers base) {
            this.base = base;
        }

        @Override
        public List<ItemAttributeModifiers.Entry> modifiers() {
            return entries == null ? base.modifiers() : Collections.unmodifiableList(entries);
        }

        @Override
        public void addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
            start();
            Key key = new Key(attribute, modifier.id());
            if (byKey.containsKey(key)) {
                return;
            }
            ItemAttributeModifiers.Entry entry = new ItemAttributeModifiers.Entry(attribute, modifier, slot);
            entries.add(entry);
            byKey.put(key, entry);
        }

        @Override
        public void clearModifiers() {
            start();
            entries.clear();
            byKey.clear();
        }

        private void start() {
            if (entries == null) {
                entries = new ArrayList<>(base.modifiers());
                byKey = new HashMap<>();
                for (ItemAttributeModifiers.Entry entry : base.modifiers()) {
                    byKey.put(new Key(entry.attribute(), entry.modifier().id()), entry);
                }
            }
        }

        ItemAttributeModifiers build() {
            return entries == null ? base : new ItemAttributeModifiers(List.copyOf(entries), base.showInTooltip());
        }

        private record Key(Holder<Attribute> attribute, ResourceLocation id) {}
    }
}
