package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Players: {@code actuallyHurt} is overridden without calling the one of {@code LivingEntity}, so the damage taken is read
 * here the same way as in {@link LivingEntityEventsMixin}. End of the player tick like NeoForge's {@code PlayerTickEvent.Post}
 * (last line of {@code Player#tick}), only for server players.
 */
@Mixin(Player.class)
public abstract class PlayerEventsMixin {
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
            FabricEventsHelper.livingDamaged((Player) (Object) this, source, taken.get());
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void stormcaller$tickEnd(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            FabricEventsHelper.playerTickEnd(player);
        }
    }
}
