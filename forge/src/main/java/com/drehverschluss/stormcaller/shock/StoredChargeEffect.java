package com.drehverschluss.stormcaller.shock;

import com.drehverschluss.stormcaller.fx.client.StoredChargeHudExtensions;
import java.util.function.Consumer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.spell_engine.api.effect.CustomStatusEffect;

/**
 * The effect Stored Charge ({@link StormcallerEffects#STORED_CHARGE}) on Forge, made through
 * {@code IRegistryHelper#storedChargeEffect}: a plain Spell Engine effect plus its HUD icon with the number of charges.
 */
public class StoredChargeEffect extends CustomStatusEffect {
    public StoredChargeEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /**
     * Forge 1.20.1: client extensions come from the effect itself (1.21.1: RegisterClientExtensionsEvent).
     * Forge calls this on the client only; the HUD class is loaded only then.
     */
    @Override
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept(StoredChargeHudExtensions.extensions());
    }
}
