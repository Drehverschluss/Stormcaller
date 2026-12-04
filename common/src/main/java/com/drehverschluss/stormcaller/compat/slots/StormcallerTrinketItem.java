package com.drehverschluss.stormcaller.compat.slots;

import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import com.google.common.collect.Multimap;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.casting.SpellCaster;
import org.jetbrains.annotations.Nullable;

/**
 * A Stormcaller ring, amulet or relic, worn in a slot of the slot mod ({@link SlotCompat}). The loader module attaches
 * the item to its slot mod (Forge: {@code StormcallerCurioItem}, a subclass with the Curios interface).
 * <ul>
 *   <li>Attributes come from {@code trinkets.json} and are only given through the slot mod ({@link #addSlotModifiers},
 *   no vanilla attribute modifiers, so they never work from the hand). The modifier UUID is derived from the UUID the
 *   slot mod gives each slot, so the same ring in two ring slots counts twice (Forge 1.20.1: UUIDs instead of ids).</li>
 *   <li>Relics carry their spell in the {@code spell_engine:spell_container} item data (set in {@link SlotItems}) and
 *   cannot be taken off while that spell (or the item) is on cooldown ({@link #isLocked}), like the relics of Relics
 *   (RPG Series).</li>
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
     * Adds the attributes of {@code trinkets.json} for this item in the slot with the given UUID.
     *
     * @param slotUuid UUID of the slot (given by the slot mod)
     */
    public void addSlotModifiers(UUID slotUuid, Multimap<Attribute, AttributeModifier> modifiers) {
        String itemPath = BuiltInRegistries.ITEM.getKey(this).getPath();
        for (net.spell_engine.rpg_series.config.AttributeModifier entry : StormcallerTrinkets.attributes(def)) {
            ResourceLocation attributeId = ResourceLocation.tryParse(entry.attribute);
            if (attributeId == null) {
                continue;
            }
            UUID modifierId = UUID.nameUUIDFromBytes((slotUuid + "/" + itemPath + "/" + attributeId).getBytes(StandardCharsets.UTF_8));
            BuiltInRegistries.ATTRIBUTE.getOptional(attributeId).ifPresent(attribute -> modifiers.put(attribute,
                    new AttributeModifier(modifierId, itemPath, entry.value, entry.operation)));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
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
        return SpellRegistry.from(player.level()).getHolder(ResourceKey.create(SpellRegistry.KEY, def.spell()))
                .map(spell -> caster.getCooldownManager().isCoolingDown(spell))
                .orElse(false);
    }

    /** Sound when the item is put into its slot. */
    public SoundEvent equipSound() {
        return def.kind() == StormcallerTrinkets.Kind.JEWELRY
                ? SoundEvents.ARMOR_EQUIP_GOLD
                : SoundEvents.ARMOR_EQUIP_GENERIC;
    }
}
