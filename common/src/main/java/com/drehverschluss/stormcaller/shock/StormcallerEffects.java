package com.drehverschluss.stormcaller.shock;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import com.drehverschluss.stormcaller.spell.StormWardEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.spell_engine.api.effect.CustomStatusEffect;

import java.util.function.Supplier;

/** Status effects of Stormcaller. */
public final class StormcallerEffects {
    /** "Shocked": stages of extra lightning damage taken, every shock adds one (all targets). */
    public static final Holder<MobEffect> SHOCKED = effect("shocked", ShockedEffect::new);

    /** Short slow of a shocked target, hidden (no icon, no particles). */
    public static final Holder<MobEffect> SHOCK_SLOW = effect("shock_slow", ShockSlowEffect::new);

    /** Skill tree, Charged Roll: the next shock roll of the bearer succeeds, then the effect is gone ({@link ShockHandler}). */
    public static final Holder<MobEffect> CHARGED_ROLL = effect("charged_roll",
            () -> new CustomStatusEffect(MobEffectCategory.BENEFICIAL, ShockedEffect.COLOR));

    /**
     * Skill tree, Eye of the Storm: the next spell in {@code #stormcaller:eye_of_the_storm} is cast instantly (Spell Engine
     * {@code InstantCast}, registered in {@code spell.SkillMechanics}). A stash effect, used up by that cast.
     */
    public static final Holder<MobEffect> EYE_OF_THE_STORM = effect("eye_of_the_storm",
            () -> new CustomStatusEffect(MobEffectCategory.BENEFICIAL, 0xC8E6FF));

    /** Skill tree, Storm Ward: absorbs damage, melee attackers may be shocked (stash of the spell). */
    public static final Holder<MobEffect> STORM_WARD = effect("storm_ward",
            () -> new StormWardEffect(0x8FB8FF));

    /**
     * Skill tree, Static Rain: slow of the Thunderstorm hits, {@link #STATIC_RAIN_PER_STAGE} per stage
     * (normal targets stage 2 = -30 %, bosses stage 1 = -15 %).
     */
    public static final double STATIC_RAIN_PER_STAGE = 0.15;
    public static final Holder<MobEffect> STATIC_RAIN = effect("static_rain",
            () -> new CustomStatusEffect(MobEffectCategory.HARMFUL, 0x7A8CB0)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, Stormcaller.id("static_rain"), -STATIC_RAIN_PER_STAGE,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));

    /**
     * Amber Lightning Staff, Stored Charge: stage = charges (1 to {@code [stored_charge] max_charges}). At full charge the
     * next Lightning Bolt cast with the staff discharges ({@link com.drehverschluss.stormcaller.spell.StoredCharge}).
     */
    public static final Holder<MobEffect> STORED_CHARGE = effect("stored_charge",
            () -> new CustomStatusEffect(MobEffectCategory.BENEFICIAL, 0xF2A93B));

    private StormcallerEffects() {}

    /** Mod init: loads this class, which registers the effects. */
    public static void register() {}

    private static Holder<MobEffect> effect(String name, Supplier<? extends MobEffect> factory) {
        return Services.REGISTRY.register(Registries.MOB_EFFECT, Stormcaller.id(name), factory);
    }
}
