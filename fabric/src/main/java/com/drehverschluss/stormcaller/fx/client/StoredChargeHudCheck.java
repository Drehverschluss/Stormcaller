package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.shock.StormcallerEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Watches the optional HUD hook of Stored Charge on Fabric ({@code mixin.fabric.client.GuiEffectIconMixin}). Vanilla shows
 * the effect icons when the HUD is visible and no inventory screen shows the effects; if Stored Charge is shown for 40 frames
 * in a row without the hook being called, another mod has rebuilt {@code Gui#renderEffects} and the hook does not fit. Then
 * one WARN line, nothing else: the game uses the vanilla icon without the charge count. (A check of the mixin itself at load
 * time does not work: MixinExtras adds its call sites after the mixin config plugin runs.)
 */
public final class StoredChargeHudCheck {
    private static final int FRAMES = 40;
    private static boolean drawnThisFrame;
    private static int missed;
    private static boolean warned;

    private StoredChargeHudCheck() {}

    /** The hook handled the Stored Charge icon in this frame. */
    public static void drawn() {
        drawnThisFrame = true;
    }

    /** After the HUD of a frame. */
    public static void afterHud() {
        boolean drawn = drawnThisFrame;
        drawnThisFrame = false;
        if (warned) {
            return;
        }
        if (!shown()) {
            missed = 0;
            return;
        }
        if (drawn) {
            missed = 0;
        } else if (++missed >= FRAMES) {
            warned = true;
            Stormcaller.LOGGER.warn("Stormcaller: could not hook into Gui#renderEffects (probably changed by another mod); the HUD"
                    + " icon of Stored Charge shows no charge count. Everything else works as usual.");
        }
    }

    /** Vanilla would show the Stored Charge icon on the HUD in this frame. */
    private static boolean shown() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui
                || mc.screen instanceof EffectRenderingInventoryScreen<?> screen && screen.canSeeEffects()) {
            return false;
        }
        MobEffectInstance effect = mc.player.getEffect(StormcallerEffects.STORED_CHARGE.get());
        return effect != null && effect.showIcon();
    }
}
