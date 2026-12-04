package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.config.ConfigKey;
import com.drehverschluss.stormcaller.config.StormcallerConfigSpec;
import com.drehverschluss.stormcaller.fx.client.StormcallerClientConfig.Strength;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The file of the client config of Stormcaller ({@code config/stormcaller-client.toml}) as a Forge
 * {@link ForgeConfigSpec}. Only changes what this client draws. The keys are in {@link StormcallerClientConfig}.
 */
public final class StormcallerClientConfigSpec {
    public static final ForgeConfigSpec SPEC;
    /** The value of every key of {@link StormcallerClientConfig}. */
    private static final Map<ConfigKey<?>, ForgeConfigSpec.ConfigValue<?>> VALUES = new IdentityHashMap<>();

    public static final ForgeConfigSpec.BooleanValue ARCS_ENABLED;
    public static final ForgeConfigSpec.EnumValue<Strength> STRENGTH;
    public static final ForgeConfigSpec.IntValue MAX_ARCS;
    public static final ForgeConfigSpec.BooleanValue CRYSTAL_ARCS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Lightning visuals of the Stormcaller spells.").push("fx");
        ARCS_ENABLED = builder
                .comment("Draw lightning arcs: jumps between targets, arcs at impacts, the Lightning Nova ring and strikes.",
                         "Flashes, sparks and the bodies of flying projectiles are always drawn. Spells work the same either way.")
                .define("arcs_enabled", true);
        STRENGTH = builder
                .comment("FULL: branches, wide glow and sky flashes. REDUCED: thinner, no branches, fewer sparks, no sky flash.")
                .defineEnum("strength", Strength.FULL);
        MAX_ARCS = builder
                .comment("Most lightning arcs at the same time. When more arrive, the oldest ones are removed.")
                .defineInRange("max_arcs", 64, 0, 1024);
        builder.pop();
        builder.comment("Looks of Stormcaller items.").push("items");
        CRYSTAL_ARCS = builder
                .comment("Small arcs jump at the crystal of the Stormbringer Staff now and then while it is held.")
                .define("crystal_arcs", true);
        builder.pop();
        SPEC = builder.build();

        put(StormcallerClientConfig.ARCS_ENABLED, ARCS_ENABLED);
        put(StormcallerClientConfig.STRENGTH, STRENGTH);
        put(StormcallerClientConfig.MAX_ARCS, MAX_ARCS);
        put(StormcallerClientConfig.CRYSTAL_ARCS, CRYSTAL_ARCS);
    }

    private StormcallerClientConfigSpec() {}

    /** The value of a key of {@link StormcallerClientConfig}, null for an unknown key. */
    public static ForgeConfigSpec.ConfigValue<?> value(ConfigKey<?> key) {
        return VALUES.get(key);
    }

    private static void put(ConfigKey<?> key, ForgeConfigSpec.ConfigValue<?> value) {
        StormcallerConfigSpec.put(VALUES, key, value, "Stormcaller client config");
    }
}
