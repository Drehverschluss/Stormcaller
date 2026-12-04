package com.drehverschluss.stormcaller.attribute;

import com.drehverschluss.stormcaller.Stormcaller;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import com.drehverschluss.stormcaller.platform.Services;
import java.util.function.Supplier;

/**
 * Attributes of Stormcaller.
 * <p>
 * {@code stormcaller:shock_chance} follows the layout of Spell Power's critical chance: base 100, a value of 108 means
 * 8 % chance. Equipment uses {@code ADD_MULTIPLIED_BASE} ("multiply"), so 0.02 shows as "+2% Shock Chance".
 */
public final class StormcallerAttributes {
    public static final ResourceLocation SHOCK_CHANCE_ID = Stormcaller.id("shock_chance");
    public static final Supplier<Attribute> SHOCK_CHANCE = Services.REGISTRY.register(Registries.ATTRIBUTE, SHOCK_CHANCE_ID,
            () -> new RangedAttribute("attribute.name.stormcaller.shock_chance", 100.0, 100.0, 1000.0).setSyncable(true));

    private StormcallerAttributes() {}

    /** Registers the attribute (when this class loads) and gives it to every player. */
    public static void register() {
        Services.REGISTRY.addPlayerAttribute(SHOCK_CHANCE);
    }

    /**
     * Shock chance of an entity as a fraction (0.08 = 8 %). Entities without the attribute have 0.
     */
    public static double shockChance(LivingEntity entity) {
        AttributeInstance instance = entity.getAttribute(SHOCK_CHANCE.get());
        if (instance == null) {
            return 0.0;
        }
        return Math.max(0.0, instance.getValue() / 100.0 - 1.0);
    }
}
