package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code ServerPlayer#die} does not call the one of {@code LivingEntity}. Forge 1.20.1 fires {@code LivingDeathEvent}
 * there right after {@code gameEvent(ENTITY_DIE)}, before the death message and the drops.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEventsMixin {
    @Inject(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;)V",
            ordinal = 0, shift = At.Shift.AFTER))
    private void stormcaller$livingDeath(DamageSource source, CallbackInfo ci) {
        FabricEventsHelper.livingDeath((ServerPlayer) (Object) this, source);
    }
}
