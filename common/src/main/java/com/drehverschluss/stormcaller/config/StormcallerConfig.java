package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.platform.Services;

/**
 * Server config of Stormcaller ({@code config/stormcaller-server.toml}): the keys and their defaults. The loader module
 * defines the file itself (comments, ranges); values are read through {@link Services#CONFIG}.
 * <p>
 * The server values are synced to every client on login, so item tooltips on the client show the same values the
 * server uses for the real attributes.
 */
public final class StormcallerConfig {
    private static final ConfigKey.Type SERVER = ConfigKey.Type.SERVER;

    public static final String WIZARDS_TIER_ONE_SECTION = "wizards_tier_one";
    public static final ConfigKey.Bool WIZARDS_TIER_ONE_ENABLED = new ConfigKey.Bool(SERVER, WIZARDS_TIER_ONE_SECTION, "enabled", true);
    public static final ConfigKey.Num WIZARD_ROBE_LIGHTNING = new ConfigKey.Num(SERVER, WIZARDS_TIER_ONE_SECTION, "wizard_robe_lightning", 0.2);
    public static final ConfigKey.Num WIZARD_STAFF_LIGHTNING = new ConfigKey.Num(SERVER, WIZARDS_TIER_ONE_SECTION, "wizard_staff_lightning", 5.0);

    public static final String SHOCK_SECTION = "shock";
    public static final ConfigKey.Num SHOCK_STUN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "stun_seconds", 0.5);
    public static final ConfigKey.Num NOVA_STUN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "nova_stun_seconds", 1.5);
    public static final ConfigKey.Num SHOCK_STUN_PAUSE_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "stun_pause_seconds", 2.0);
    public static final ConfigKey.Bool SHOCK_STUN_PLAYERS = new ConfigKey.Bool(SERVER, SHOCK_SECTION, "stun_players", false);
    public static final ConfigKey.Num SHOCKED_DAMAGE_PER_STAGE = new ConfigKey.Num(SERVER, SHOCK_SECTION, "shocked_damage_per_stage", 0.05);
    public static final ConfigKey.Int SHOCKED_MAX_STAGES = new ConfigKey.Int(SERVER, SHOCK_SECTION, "shocked_max_stages", 5);
    public static final ConfigKey.Num SHOCKED_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "shocked_seconds", 8.0);
    public static final ConfigKey.Bool SLOW_ENABLED = new ConfigKey.Bool(SERVER, SHOCK_SECTION, "slow_enabled", true);
    public static final ConfigKey.Num SLOW_AMOUNT = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_amount", 0.5);
    public static final ConfigKey.Num SLOW_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_seconds", 1.0);
    public static final ConfigKey.Num SLOW_COOLDOWN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_cooldown_seconds", 3.0);

    public static final String RICOCHET_SECTION = "ricochet";
    public static final ConfigKey.Bool RICOCHET_FIX_ALL_SPELLS = new ConfigKey.Bool(SERVER, RICOCHET_SECTION, "fix_ricochet_all_spells", false);
    /** Name of {@link #RICOCHET_FIX_ALL_SPELLS} up to 0.2.0 (renamed in 0.3.0); the loader takes an old value over once. */
    public static final String RICOCHET_FIX_ALL_SPELLS_OLD_KEY = "fix_all_spells";

    public static final String TRADES_SECTION = "trades";
    public static final ConfigKey.Bool TRADES_WIZARD_MERCHANT = new ConfigKey.Bool(SERVER, TRADES_SECTION, "wizard_merchant", true);

    public static final String SKILL_TREE_SECTION = "skill_tree";
    /** "auto", "own_tab" or "class_tree". */
    public static final ConfigKey.Str SKILL_TREE_MODE = new ConfigKey.Str(SERVER, SKILL_TREE_SECTION, "mode", "class_tree");
    public static final ConfigKey.Bool SKILL_TREE_WEAPON_SKILLS = new ConfigKey.Bool(SERVER, SKILL_TREE_SECTION, "weapon_skills", true);
    /** "respace" or "gap". */
    public static final ConfigKey.Str SKILL_TREE_CLASS_TREE_LAYOUT = new ConfigKey.Str(SERVER, SKILL_TREE_SECTION, "class_tree_layout", "respace");
    public static final ConfigKey.Bool SKILL_TREE_CLASS_LOCK = new ConfigKey.Bool(SERVER, SKILL_TREE_SECTION, "class_lock", true);

    public static final String BALL_LIGHTNING_SECTION = "ball_lightning";
    public static final ConfigKey.Int BALL_MAX_STAFF_BALLS = new ConfigKey.Int(SERVER, BALL_LIGHTNING_SECTION, "max_staff_balls", 3);

    public static final String STORED_CHARGE_SECTION = "stored_charge";
    public static final ConfigKey.Int STORED_CHARGE_MAX = new ConfigKey.Int(SERVER, STORED_CHARGE_SECTION, "max_charges", 5);
    public static final ConfigKey.Int STORED_CHARGE_EXTRA_RICOCHETS = new ConfigKey.Int(SERVER, STORED_CHARGE_SECTION, "extra_ricochets", 2);
    public static final ConfigKey.Num STORED_CHARGE_DECAY_SECONDS = new ConfigKey.Num(SERVER, STORED_CHARGE_SECTION, "decay_seconds", 15.0);
    public static final ConfigKey.Num STORED_CHARGE_SHOCK_CHANCE = new ConfigKey.Num(SERVER, STORED_CHARGE_SECTION, "discharge_shock_chance", 1.0);
    public static final ConfigKey.Bool STORED_CHARGE_DISCHARGE_HITS_CHARGE = new ConfigKey.Bool(SERVER, STORED_CHARGE_SECTION, "discharge_hits_charge", false);

    private StormcallerConfig() {}

    /** Value of a config entry, or its default while the server config is not loaded (e.g. in the main menu). */
    public static boolean get(ConfigKey.Bool key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry, or its default while the server config is not loaded (e.g. in the main menu). */
    public static int get(ConfigKey.Int key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry, or its default while the server config is not loaded (e.g. in the main menu). */
    public static double get(ConfigKey.Num key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry, or its default while the server config is not loaded (e.g. in the main menu). */
    public static String get(ConfigKey.Str key) {
        return Services.CONFIG.get(key);
    }
}
