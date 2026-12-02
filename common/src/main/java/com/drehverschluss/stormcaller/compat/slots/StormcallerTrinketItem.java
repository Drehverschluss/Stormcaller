package com.drehverschluss.stormcaller.compat.slots;

import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.casting.SpellCaster;

import java.util.List;

/**
 * A Stormcaller ring, amulet or relic, worn in a slot of the slot mod ({@link SlotCompat}). The loader module attaches
 * the item to its slot mod (NeoForge: {@code StormcallerCurioItem}, a subclass with the Curios interface).
 * <ul>
 *   <li>Attributes come from {@code trinkets.json} and are only given through the slot mod ({@link #addSlotModifiers},
 *   no vanilla attribute component, so they never work from the hand). The modifier id contains the slot id, so the
 *   same ring in two ring slots counts twice.</li>
 *   <li>Relics carry their spell in the {@code spell_engine:spell_container} component (set in {@link SlotItems}) and
 *   cannot be taken off while that spell (or the item) is on cooldown ({@link #isOnCooldown}), like the relics of
 *   Relics (RPG Series).</li>
 * </ul>
 */
public class StormcallerTrinketItem extends Item {
    private final StormcallerTrinkets.Def def;

    public StormcallerTrinketItem(Properties properties, StormcallerTrinkets.Def def) {
        super(properties);
        this.def = def;
    }

    public StormcallerTrinkets.Def def() {
        return def;
    }

    /**
     * Adds the attributes of {@code trinkets.json} for this item in the slot with the given modifier id.
     *
     * @param slotId modifier id of the slot (given by the slot mod)
     */
    public void addSlotModifiers(ResourceLocation slotId, Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        String itemPath = BuiltInRegistries.ITEM.getKey(this).getPath();
        for (net.spell_engine.rpg_series.config.AttributeModifier entry : StormcallerTrinkets.attributes(def)) {
            ResourceLocation attributeId = ResourceLocation.tryParse(entry.attribute);
            if (attributeId == null) {
                continue;
            }
            BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).ifPresent(attribute -> modifiers.put(attribute,
                    new AttributeModifier(slotId.withSuffix("/" + itemPath + "/" + attributeId.getPath()), entry.value, entry.operation)));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (def.kind() == StormcallerTrinkets.Kind.JEWELRY) {
            tooltip.add(Component.translatable(Util.makeDescriptionId("item", def.id()) + ".lore")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GOLD));
        }
    }

    /** A relic that may not be taken off right now (not in creative mode). */
    public boolean isLocked(Player player, ItemStack stack) {
        return def.kind() == StormcallerTrinkets.Kind.RELIC && !player.isCreative() && isOnCooldown(player, stack);
    }

    /** True while the item or its spell is on cooldown. */
    public boolean isOnCooldown(Player player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return true;
        }
        if (def.spell() == null || !(player instanceof SpellCaster.Player caster)) {
            return false;
        }
        return SpellRegistry.from(player.level()).getHolder(def.spell())
                .map(spell -> caster.getCooldownManager().isCoolingDown(spell))
                .orElse(false);
    }

    /** Sound when the item is put into its slot. */
    public SoundEvent equipSound() {
        return def.kind() == StormcallerTrinkets.Kind.JEWELRY
                ? SoundEvents.ARMOR_EQUIP_GOLD.value()
                : SoundEvents.ARMOR_EQUIP_GENERIC.value();
    }
}
