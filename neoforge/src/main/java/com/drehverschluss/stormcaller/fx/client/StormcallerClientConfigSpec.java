package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.config.ConfigKey;
import java.util.IdentityHashMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

import static com.drehverschluss.stormcaller.fx.client.StormcallerClientConfig.*;

/**
 * The file of the client config of Stormcaller ({@code config/stormcaller-client.toml}) as a NeoForge
 * {@link ModConfigSpec}. Names and defaults come from the keys in {@link StormcallerClientConfig} (common). Only
 * changes what this client draws.
 */
public final class StormcallerClientConfigSpec {
    public static final ModConfigSpec SPEC;
    /** The value of every key of {@link StormcallerClientConfig}. */
    public static final Map<ConfigKey<?>, ModConfigSpec.ConfigValue<?>> VALUES = new IdentityHashMap<>();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Lightning visuals of the Stormcaller spells.").push(FX_SECTION);
        put(ARCS_ENABLED, builder
                .comment("Draw lightning arcs: jumps between targets, arcs at impacts, the Lightning Nova ring and strikes.",
                         "Flashes, sparks and the bodies of flying projectiles are always drawn. Spells work the same either way.")
                .define(ARCS_ENABLED.name(), ARCS_ENABLED.defaultValue().booleanValue()));
        put(STRENGTH, builder
                .comment("FULL: branches, wide glow and sky flashes. REDUCED: thinner, no branches, fewer sparks, no sky flash.")
                .defineEnum(STRENGTH.name(), STRENGTH.defaultValue()));
        put(MAX_ARCS, builder
                .comment("Most lightning arcs at the same time. When more arrive, the oldest ones are removed.")
                .defineInRange(MAX_ARCS.name(), MAX_ARCS.defaultValue().intValue(), 0, 1024));
        builder.pop();
        builder.comment("Looks of Stormcaller items.").push(ITEMS_SECTION);
        put(CRYSTAL_ARCS, builder
                .comment("Small arcs jump at the crystal of the Stormbringer Staff now and then while it is held.")
                .define(CRYSTAL_ARCS.name(), CRYSTAL_ARCS.defaultValue().booleanValue()));
        builder.pop();
        SPEC = builder.build();
    }

    private StormcallerClientConfigSpec() {}

    /** Remembers the value of a key; the path in the file must be the one of the key. */
    private static void put(ConfigKey<?> key, ModConfigSpec.ConfigValue<?> value) {
        if (!value.getPath().equals(key.path())) {
            throw new IllegalStateException("Stormcaller client config: key " + key + " defined at " + value.getPath());
        }
        if (VALUES.put(key, value) != null) {
            throw new IllegalStateException("Stormcaller client config: key " + key + " defined twice");
        }
    }
}
