package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricEventsHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Death of a server player: {@code ServerPlayer#die} does not call the one of {@code LivingEntity} (NeoForge hooks both). */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEventsMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void stormcaller$die(DamageSource source, CallbackInfo ci) {
        FabricEventsHelper.livingDeath((ServerPlayer) (Object) this, source);
    }
}
