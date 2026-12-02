package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.config.ConfigKey;
import com.drehverschluss.stormcaller.config.ConfigSpec;
import com.drehverschluss.stormcaller.platform.Services;
import java.util.List;
import java.util.Map;

/**
 * Client config of Stormcaller ({@code config/stormcaller/client.json}): keys, defaults, ranges, comments and the
 * layout of the file ({@link #SPEC}). Only changes what this client draws.
 */
public final class StormcallerClientConfig {
    public enum Strength { REDUCED, FULL }

    private static final ConfigKey.Type CLIENT = ConfigKey.Type.CLIENT;

    public static final String FX_SECTION = "fx";
    public static final ConfigKey.Bool ARCS_ENABLED = new ConfigKey.Bool(CLIENT, FX_SECTION, "arcs_enabled", true,
            "Draw lightning arcs: jumps between targets, arcs at impacts, the Lightning Nova ring and strikes.",
            "Flashes, sparks and the bodies of flying projectiles are always drawn. Spells work the same either way.");
    public static final ConfigKey.Choice<Strength> STRENGTH = new ConfigKey.Choice<>(CLIENT, FX_SECTION, "strength", Strength.FULL,
            "FULL: branches, wide glow and sky flashes. REDUCED: thinner, no branches, fewer sparks, no sky flash.");
    public static final ConfigKey.Int MAX_ARCS = new ConfigKey.Int(CLIENT, FX_SECTION, "max_arcs", 64, 0, 1024,
            "Most lightning arcs at the same time. When more arrive, the oldest ones are removed.");

    public static final String ITEMS_SECTION = "items";
    public static final ConfigKey.Bool CRYSTAL_ARCS = new ConfigKey.Bool(CLIENT, ITEMS_SECTION, "crystal_arcs", true,
            "Small arcs jump at the crystal of the Stormbringer Staff now and then while it is held.");

    /** The file: sections in the order of the old TOML file. */
    public static final ConfigSpec SPEC = new ConfigSpec("client", CLIENT,
            List.of(
                    "Client config of Stormcaller: only changes what this client draws.",
                    "Changes take effect on the next start or when the resources are reloaded (F3+T).",
                    "Every section explains its values in its _comment, with default and range. Stormcaller writes the _comment entries anew on every load.",
                    "A value out of range is set to the nearest allowed value. An unknown choice or a value of the wrong type gets the default."
                            + " Unknown keys are removed. Each of these is a warning in the log, and the file as it was is kept as client.json.bak.",
                    "If this file is not valid JSON, Stormcaller does not change it, uses the defaults and reports it in the log and in the chat."),
            List.of(
                    new ConfigSpec.Section(FX_SECTION, false, "Lightning visuals of the Stormcaller spells."),
                    new ConfigSpec.Section(ITEMS_SECTION, false, "Looks of Stormcaller items.")),
            List.of(ARCS_ENABLED, STRENGTH, MAX_ARCS, CRYSTAL_ARCS),
            Map.of());

    private StormcallerClientConfig() {}

    public static boolean arcsEnabled() {
        return Services.CONFIG.get(ARCS_ENABLED);
    }

    public static boolean reduced() {
        return Services.CONFIG.get(STRENGTH) == Strength.REDUCED;
    }

    public static boolean crystalArcs() {
        return Services.CONFIG.get(CRYSTAL_ARCS);
    }

    public static int maxArcs() {
        return Services.CONFIG.get(MAX_ARCS);
    }
}
