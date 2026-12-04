package com.drehverschluss.stormcaller.fx.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

/** Forge client extension of Stored Charge: the HUD icon with the number of charges ({@link StoredChargeHud}). */
public final class StoredChargeHudExtensions {
    private StoredChargeHudExtensions() {}

    /**
     * The extension of the effect. Forge 1.20.1 asks the effect for it ({@code MobEffect#initializeClient}, overridden in
     * {@link com.drehverschluss.stormcaller.shock.StoredChargeEffect}); on 1.21.1 it came through
     * RegisterClientExtensionsEvent.
     */
    public static IClientMobEffectExtensions extensions() {
        return new IClientMobEffectExtensions() {
            @Override
            public boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics graphics, int x, int y, float z, float alpha) {
                return StoredChargeHud.renderIcon(instance, graphics, x, y, alpha);
            }
        };
    }
}
