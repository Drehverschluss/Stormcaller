package com.drehverschluss.stormcaller.fx.client;

import com.drehverschluss.stormcaller.config.ConfigKey;
import com.drehverschluss.stormcaller.platform.Services;

/**
 * Client config of Stormcaller ({@code config/stormcaller-client.toml}): the keys and their defaults. Only changes what
 * this client draws. The loader module defines the file itself (comments, ranges).
 */
public final class StormcallerClientConfig {
    public enum Strength { REDUCED, FULL }

    private static final ConfigKey.Type CLIENT = ConfigKey.Type.CLIENT;

    public static final String FX_SECTION = "fx";
    public static final ConfigKey.Bool ARCS_ENABLED = new ConfigKey.Bool(CLIENT, FX_SECTION, "arcs_enabled", true);
    public static final ConfigKey.Choice<Strength> STRENGTH = new ConfigKey.Choice<>(CLIENT, FX_SECTION, "strength", Strength.FULL);
    public static final ConfigKey.Int MAX_ARCS = new ConfigKey.Int(CLIENT, FX_SECTION, "max_arcs", 64);

    public static final String ITEMS_SECTION = "items";
    public static final ConfigKey.Bool CRYSTAL_ARCS = new ConfigKey.Bool(CLIENT, ITEMS_SECTION, "crystal_arcs", true);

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
