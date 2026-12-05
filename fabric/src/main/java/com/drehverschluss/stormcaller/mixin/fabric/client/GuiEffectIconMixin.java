package com.drehverschluss.stormcaller.mixin.fabric.client;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.fx.client.StoredChargeHud;
import com.drehverschluss.stormcaller.fx.client.StoredChargeHudCheck;
import com.drehverschluss.stormcaller.shock.StormcallerEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * HUD icon of Stored Charge on Fabric, in place of Forge's {@code IClientMobEffectExtensions#renderGuiIcon}.
 * <p>
 * Vanilla 1.20.1 {@code Gui#renderEffects} draws the background of each effect at once and collects the icon blits as
 * {@code Runnable}s (run after the loop). Forge 1.20.1 asks the extension right after the background and the alpha, before
 * the sprite lookup, and skips the vanilla icon when it returns true. Here the {@code list.add(...)} of the vanilla icon is
 * wrapped: for Stored Charge {@link StoredChargeHud#renderIcon} draws at once (same moment as on Forge) and the vanilla icon
 * is not added. Position and alpha are the copies the vanilla lambda captures (int locals 4 and 5, float local 1 at that
 * point, slots 14, 15 and 16: checked against the Mojang bytecode of 1.20.1); they hold the same values Forge passes
 * ({@code k}, {@code l}, {@code f}).
 * <p>
 * Optional: own mixin config with {@code required: false} and {@code require = 0}. If another mod rebuilt
 * {@code renderEffects} so that the hook does not fit, the game runs on without it; {@link StoredChargeHudCheck} notices that
 * the icon was shown without this hook and writes one WARN line. Only the charge count is missing then. If drawing the icon
 * fails at runtime, the vanilla icon is used (one WARN line).
 */
@Mixin(Gui.class)
public abstract class GuiEffectIconMixin {
    @Unique
    private static boolean stormcaller$failed;

    @WrapOperation(method = "renderEffects", require = 0,
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean stormcaller$storedChargeIcon(List<Object> icons, Object icon, Operation<Boolean> original,
                                                 @Local(argsOnly = true) GuiGraphics graphics,
                                                 @Local MobEffectInstance instance,
                                                 @Local(ordinal = 4) int x, @Local(ordinal = 5) int y,
                                                 @Local(ordinal = 1) float alpha) {
        if (instance.getEffect() == StormcallerEffects.STORED_CHARGE.get() && !stormcaller$failed) {
            StoredChargeHudCheck.drawn();
            try {
                if (StoredChargeHud.renderIcon(instance, graphics, x, y, alpha)) {
                    return false;
                }
            } catch (RuntimeException e) {
                stormcaller$failed = true;
                Stormcaller.LOGGER.warn("Stormcaller: the HUD icon of Stored Charge could not be drawn, using the plain icon ({})", e.toString());
            }
        }
        return original.call(icons, icon);
    }
}
