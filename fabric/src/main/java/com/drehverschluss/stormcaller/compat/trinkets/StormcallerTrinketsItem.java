package com.drehverschluss.stormcaller.compat.trinkets;

import com.drehverschluss.stormcaller.compat.slots.StormcallerTrinketItem;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A Stormcaller ring, amulet or relic in a Trinkets slot: the Trinkets side of {@link StormcallerTrinketItem}, like
 * {@code StormcallerCurioItem} on NeoForge. Registered as its own {@link Trinket} ({@link TrinketsItemFactory}). The slots
 * come from the Spell Engine tags the items already have ({@code spell_engine:spell_ring/spell_necklace/spell_trinket});
 * Spell Engine's built-in data pack {@code trinkets_compat} links them to the Trinkets slots.
 * <ul>
 *   <li>Attributes only through the slot ({@link #getModifiers}), modifier id with the slot id, as on Curios.</li>
 *   <li>Equip sound in {@link #onEquip}, with the rules of the Curios item: server only, not while the player logs in
 *   (tick 100) and not when only the data of the same item in the slot changes. Trinkets calls {@code onUnequip(old)} right
 *   before {@code onEquip(new)} whenever the stack in a slot changes (also data only), but has no "previous stack" as
 *   Curios does: {@link #onUnequip} notes the old item of that slot for the {@code onEquip} that follows in the same tick.
 *   {@link #getEquipSound} stays empty, so the right-click equip of Trinkets (if another mod calls it) plays no second
 *   sound.</li>
 *   <li>Relics cannot be taken off while on cooldown ({@link #canUnequip}).</li>
 * </ul>
 */
public class StormcallerTrinketsItem extends StormcallerTrinketItem implements Trinket {
    /**
     * Last unequip on the server: entity (by UUID, so no dead, unloaded or logged-out entity is kept in memory), slot,
     * item and tick, to recognise a data-only change of the same item. One fixed set of fields, it cannot grow; the client
     * side never reads or writes it (also not in single player, where both sides share these statics).
     */
    @Nullable
    private static UUID lastEntity;
    @Nullable
    private static String lastSlot;
    @Nullable
    private static Item lastItem;
    private static long lastTime = Long.MIN_VALUE;

    public StormcallerTrinketsItem(Properties properties, StormcallerTrinkets.Def def) {
        super(properties, def);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity,
                                                                      ResourceLocation slotIdentifier) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.putAll(Trinket.super.getModifiers(stack, slot, entity, slotIdentifier));
        addSlotModifiers(slotIdentifier, modifiers);
        return modifiers;
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (!entity.level().isClientSide()) {
            lastEntity = entity.getUUID();
            lastSlot = slot.getId();
            lastItem = stack.getItem();
            lastTime = entity.level().getGameTime();
        }
    }

    @Override
    public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        Level level = entity.level();
        if (level.isClientSide()) {
            return;
        }
        boolean sameItem = entity.getUUID().equals(lastEntity) && slot.getId().equals(lastSlot) && stack.is(lastItem)
                && level.getGameTime() == lastTime;
        lastEntity = null;
        lastSlot = null;
        lastItem = null;
        // like Jewelry and Relics: not while the player logs in (the slots are filled again), not for a data-only change
        if (entity.tickCount > 100 && !sameItem) {
            level.playSound(null, entity.blockPosition(), equipSound(), entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Nullable
    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return null;
    }

    @Override
    public boolean canUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (entity instanceof Player player && isLocked(player, stack)) {
            return false;
        }
        return Trinket.super.canUnequip(stack, slot, entity);
    }
}
