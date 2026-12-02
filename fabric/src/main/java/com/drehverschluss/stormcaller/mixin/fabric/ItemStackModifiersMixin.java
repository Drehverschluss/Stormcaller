package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item attribute hooks ({@code IEventsHelper#onItemAttributeModifiers}) where the game reads the modifiers of a stack: both
 * {@code forEachModifier} methods (equipping, tooltip). NeoForge fires {@code ItemAttributeModifierEvent} at the same
 * place. The component read there is replaced by the changed modifiers; vanilla then iterates them as usual.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackModifiersMixin {
    @ModifyExpressionValue(
            method = {
                    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
                    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object stormcaller$modifiers(Object component) {
        return FabricEventsHelper.itemAttributes((ItemStack) (Object) this, (ItemAttributeModifiers) component);
    }
}
