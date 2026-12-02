package com.drehverschluss.stormcaller.compat.curios;

import com.drehverschluss.stormcaller.compat.slots.StormcallerTrinketItem;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * A Stormcaller ring, amulet or relic in a Curios slot: the Curios side of {@link StormcallerTrinketItem}. Curios itself
 * attaches its item capability to every {@code ICurioItem}; the Accessories compatibility layer turns them into
 * accessories the same way. Only loaded with Curios installed ({@link CuriosItemFactory}).
 */
public class StormcallerCurioItem extends StormcallerTrinketItem implements ICurioItem {
    public StormcallerCurioItem(Properties properties, StormcallerTrinkets.Def def) {
        super(properties, def);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.putAll(ICurioItem.super.getAttributeModifiers(slotContext, id, stack));
        addSlotModifiers(id, modifiers);
        return modifiers;
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
        return new ICurio.SoundInfo(equipSound(), 1.0F, 1.0F);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity == null) {
            return;
        }
        Level level = entity.level();
        // like Jewelry and Relics: not while the player logs in (Curios equips everything again)
        if (!level.isClientSide() && entity.tickCount > 100 && !prevStack.is(stack.getItem())) {
            level.playSound(null, entity.blockPosition(), equipSound(), entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof Player player && isLocked(player, stack)) {
            return false;
        }
        return ICurioItem.super.canUnequip(slotContext, stack);
    }
}
