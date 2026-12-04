package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The living entity events of {@code IEventsHelper} at the places where Forge 1.20.1 fires them (patched
 * {@code LivingEntity}, read from the Forge 47.4.28 server jar):
 * <ul>
 *     <li>{@code LivingHurtEvent} in {@code actuallyHurt} right after {@code isInvulnerableTo}, before armor; damage
 *     {@code <= 0} afterwards ends the method;</li>
 *     <li>{@code LivingDamageEvent} in {@code actuallyHurt} after armor, enchantments, absorption and the "damage dealt
 *     absorbed" stat, right before {@code if (damage != 0)}; also for 0;</li>
 *     <li>{@code LivingDeathEvent} at the start of {@code die}.</li>
 * </ul>
 * {@code Player} overrides {@code actuallyHurt} without calling this one ({@code PlayerEventsMixin}), {@code ServerPlayer}
 * overrides {@code die} the same way ({@code ServerPlayerEventsMixin}).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {
    /**
     * Hurt: vanilla returns at once for invulnerable targets; Forge fires after that check, so the listeners only run for
     * damage that gets through it, and the method stops when they bring it to 0 or less. Vanilla checks the
     * invulnerability once more (no side effects).
     */
    @WrapMethod(method = "actuallyHurt")
    private void stormcaller$livingHurt(DamageSource source, float amount, Operation<Void> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.isInvulnerableTo(source)) {
            amount = FabricEventsHelper.livingHurt(self, source, amount);
            if (amount <= 0.0F) {
                return;
            }
        }
        original.call(source, amount);
    }

    /**
     * Damage: the load of the damage (parameter slot, reused by vanilla for the damage after absorption) for
     * {@code if (damage != 0)}, the only load between the absorbed stat and {@code getCombatTracker}.
     */
    @ModifyVariable(method = "actuallyHurt", argsOnly = true,
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;awardStat(Lnet/minecraft/resources/ResourceLocation;I)V"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCombatTracker()Lnet/minecraft/world/damagesource/CombatTracker;")),
            at = @At(value = "LOAD", ordinal = 0))
    private float stormcaller$livingDamage(float damage, DamageSource source) {
        FabricEventsHelper.livingDamage((LivingEntity) (Object) this, source, damage);
        return damage;
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void stormcaller$livingDeath(DamageSource source, CallbackInfo ci) {
        FabricEventsHelper.livingDeath((LivingEntity) (Object) this, source);
    }
}
