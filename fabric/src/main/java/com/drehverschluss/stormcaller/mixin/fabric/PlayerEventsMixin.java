package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The player's own {@code actuallyHurt} (it does not call the one of {@code LivingEntity}) and the end of
 * {@code Player#tick}, at the places of Forge 1.20.1 (patched {@code Player}):
 * <ul>
 *     <li>{@code LivingHurtEvent} right after {@code isInvulnerableTo}, damage {@code <= 0} ends the method;</li>
 *     <li>{@code LivingDamageEvent} right after {@code setAbsorptionAmount} (before the "damage absorbed" stat, unlike
 *     in {@code LivingEntity});</li>
 *     <li>{@code PlayerTickEvent} END as the last statement of {@code tick} (one return).</li>
 * </ul>
 */
@Mixin(Player.class)
public abstract class PlayerEventsMixin {
    @WrapMethod(method = "actuallyHurt")
    private void stormcaller$livingHurt(DamageSource source, float amount, Operation<Void> original) {
        Player self = (Player) (Object) this;
        if (!self.isInvulnerableTo(source)) {
            amount = FabricEventsHelper.livingHurt(self, source, amount);
            if (amount <= 0.0F) {
                return;
            }
        }
        original.call(source, amount);
    }

    /** The damage after absorption (parameter slot, reused by vanilla) right after {@code setAbsorptionAmount}. */
    @ModifyVariable(method = "actuallyHurt", argsOnly = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V",
                    ordinal = 0, shift = At.Shift.AFTER))
    private float stormcaller$livingDamage(float damage, DamageSource source) {
        FabricEventsHelper.livingDamage((Player) (Object) this, source, damage);
        return damage;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void stormcaller$playerTickEnd(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            FabricEventsHelper.playerTickEnd(player);
        }
    }
}
