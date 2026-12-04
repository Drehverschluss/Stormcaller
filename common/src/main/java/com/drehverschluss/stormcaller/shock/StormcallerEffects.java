package com.drehverschluss.stormcaller.shock;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import com.drehverschluss.stormcaller.spell.StormWardEffect;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.spell_engine.api.effect.CustomStatusEffect;

/** Status effects of Stormcaller. */
public final class StormcallerEffects {
    /** "Shocked": stages of extra lightning damage taken, every shock adds one (all targets). */
    public static final Supplier<MobEffect> SHOCKED = register("shocked", ShockedEffect::new);

    /** Short slow of a shocked target, hidden (no icon, no particles). */
    public static final Supplier<MobEffect> SHOCK_SLOW = register("shock_slow", ShockSlowEffect::new);

    /** Skill tree, Charged Roll: the next shock roll of the bearer succeeds, then the effect is gone ({@link ShockHandler}). */
    public static final Supplier<MobEffect> CHARGED_ROLL = register("charged_roll",
            () -> new CustomStatusEffect(MobEffectCategory.BENEFICIAL, ShockedEffect.COLOR));

    /**
     * Skill tree, Eye of the Storm: the next spell in {@code #stormcaller:eye_of_the_storm} is cast instantly (Spell Engine
     * {@code InstantCast}, registered in {@code spell.SkillMechanics}). A stash effect, used up by that cast.
     */
    public static final Supplier<MobEffect> EYE_OF_THE_STORM = register("eye_of_the_storm",
            () -> new CustomStatusEffect(MobEffectCategory.BENEFICIAL, 0xC8E6FF));

    /** Skill tree, Storm Ward: absorbs damage, melee attackers may be shocked (stash of the spell). */
    public static final Supplier<MobEffect> STORM_WARD = register("storm_ward",
            () -> new StormWardEffect(0x8FB8FF));

    /**
     * Skill tree, Static Rain: slow of the Thunderstorm hits, {@link #STATIC_RAIN_PER_STAGE} per stage
     * (normal targets stage 2 = -30 %, bosses stage 1 = -15 %).
     */
    public static final double STATIC_RAIN_PER_STAGE = 0.15;
    public static final Supplier<MobEffect> STATIC_RAIN = register("static_rain",
            () -> new CustomStatusEffect(MobEffectCategory.HARMFUL, 0x7A8CB0)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, "5f1e2c41-7a3b-4c11-9b0e-2f6d8a4e7c01", -STATIC_RAIN_PER_STAGE,
                            AttributeModifier.Operation.MULTIPLY_BASE));

    /**
     * Amber Lightning Staff, Stored Charge: stage = charges (1 to {@code [stored_charge] max_charges}). At full charge the
     * next Lightning Bolt cast with the staff discharges ({@link com.drehverschluss.stormcaller.spell.StoredCharge}).
     */
    public static final Supplier<MobEffect> STORED_CHARGE = register("stored_charge",
            // with the number of charges on the HUD icon (StoredChargeHud), the effect class comes from the loader module
            () -> Services.REGISTRY.storedChargeEffect(MobEffectCategory.BENEFICIAL, 0xF2A93B));

    private StormcallerEffects() {}

    /** Loads this class, which registers the effects (attached to the registry in this order). */
    public static void register() {
    }

    private static Supplier<MobEffect> register(String name, Supplier<? extends MobEffect> factory) {
        return Services.REGISTRY.register(Registries.MOB_EFFECT, Stormcaller.id(name), factory);
    }
}
