package com.drehverschluss.stormcaller.mixin.fabric;

import com.drehverschluss.stormcaller.platform.FabricRegistryHelper;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives every player the attributes of {@code IRegistryHelper#addPlayerAttribute} (Shock Chance). NeoForge does this with
 * {@code EntityAttributeModificationEvent}; on Fabric the default attributes are built during the bootstrap, before the
 * mod init, so they are added where vanilla builds the player's attributes.
 */
@Mixin(Player.class)
public abstract class PlayerAttributesMixin {
    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void stormcaller$addAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        FabricRegistryHelper.addPlayerAttributes(cir.getReturnValue());
    }
}
