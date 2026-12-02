package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The damage and death events of {@code IEventsHelper} at the places where NeoForge fires its events in
 * {@code LivingEntity} ({@code LivingIncomingDamageEvent}, {@code LivingDamageEvent.Post}, {@code LivingDeathEvent}).
 * {@code Player#actuallyHurt} and {@code ServerPlayer#die} do not call these methods, see {@link PlayerEventsMixin} and
 * {@link ServerPlayerEventsMixin}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {
    /** Incoming damage: in {@code hurt} after the early checks, before sleeping, shield, armor and absorption. */
    @ModifyVariable(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z"), argsOnly = true)
    private float stormcaller$incomingDamage(float amount, DamageSource source) {
        return FabricEventsHelper.incomingDamage((LivingEntity) (Object) this, source, amount);
    }

    /** The damage that is left after armor, enchantments and absorption (vanilla: {@code Math.max(damage - absorption, 0)}). */
    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"))
    private float stormcaller$damageTaken(float damage, @Share("stormcallerDamage") LocalFloatRef taken,
                                          @Share("stormcallerHurt") LocalBooleanRef hurt) {
        taken.set(damage);
        hurt.set(true);
        return damage;
    }

    // every return: the real class returns early when nothing is left after absorption (NeoForge fires then too, with 0)
    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void stormcaller$afterHurt(DamageSource source, float amount, CallbackInfo ci,
                                       @Share("stormcallerDamage") LocalFloatRef taken, @Share("stormcallerHurt") LocalBooleanRef hurt) {
        if (hurt.get()) {
            FabricEventsHelper.livingDamaged((LivingEntity) (Object) this, source, taken.get());
        }
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void stormcaller$die(DamageSource source, CallbackInfo ci) {
        FabricEventsHelper.livingDeath((LivingEntity) (Object) this, source);
    }
}
