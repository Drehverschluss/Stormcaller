package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.platform.Services;
import java.util.List;
import java.util.Map;

/**
 * Server config of Stormcaller ({@code config/stormcaller/server.json}): the keys with their defaults, ranges and
 * comments, and the layout of the file ({@link #SPEC}). Values are read through {@link Services#CONFIG}.
 * <p>
 * The server sends its values to every client on login and after {@code /reload} ({@link ServerConfigPayload}), so item
 * tooltips on the client show the same values the server uses for the real attributes.
 */
public final class StormcallerConfig {
    private static final ConfigKey.Type SERVER = ConfigKey.Type.SERVER;

    public static final String WIZARDS_TIER_ONE_SECTION = "wizards_tier_one";
    public static final ConfigKey.Bool WIZARDS_TIER_ONE_ENABLED = new ConfigKey.Bool(SERVER, WIZARDS_TIER_ONE_SECTION, "enabled", true,
            "Add Lightning Spell Power to the Wizard Robe and the Wizard Staff.");
    public static final ConfigKey.Num WIZARD_ROBE_LIGHTNING = new ConfigKey.Num(SERVER, WIZARDS_TIER_ONE_SECTION, "wizard_robe_lightning", 0.2, 0.0, 10.0,
            "Lightning Spell Power per Wizard Robe piece (multiplier on base, 0.2 = +20%).");
    public static final ConfigKey.Num WIZARD_STAFF_LIGHTNING = new ConfigKey.Num(SERVER, WIZARDS_TIER_ONE_SECTION, "wizard_staff_lightning", 5.0, 0.0, 1000.0,
            "Flat Lightning Spell Power on the Wizard Staff (main hand).");

    public static final String SHOCK_SECTION = "shock";
    public static final ConfigKey.Num SHOCK_STUN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "stun_seconds", 0.5, 0.0, 60.0,
            "Stun duration of a shock on normal targets, in seconds.");
    public static final ConfigKey.Num NOVA_STUN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "nova_stun_seconds", 1.5, 0.0, 60.0,
            "Stun duration of Lightning Nova on normal targets, in seconds (it always shocks).");
    public static final ConfigKey.Num SHOCK_STUN_PAUSE_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "stun_pause_seconds", 2.0, 0.0, 30.0,
            "Pause after a stun from a shock, in seconds: when the stun of a target ends, shocks cannot stun",
            "that target again for this long. The pause belongs to the target, so several attackers share it.",
            "Shocks in that time still give a stage of 'Shocked', but no stun, and they do not lengthen a running stun.",
            "Lightning Nova always stuns, also during the pause, and the pause starts again after its stun.",
            "Stuns of other mods or commands are not changed and do not start the pause. 0 = no pause.");
    public static final ConfigKey.Bool SHOCK_STUN_PLAYERS = new ConfigKey.Bool(SERVER, SHOCK_SECTION, "stun_players", false,
            "true: players are stunned like normal targets. false: players are slowed like bosses.",
            "Players get the 'Shocked' stages either way.");
    public static final ConfigKey.Num SHOCKED_DAMAGE_PER_STAGE = new ConfigKey.Num(SERVER, SHOCK_SECTION, "shocked_damage_per_stage", 0.05, 0.0, 10.0,
            "'Shocked' (all targets): extra lightning damage taken per stage (0.05 = +5%).",
            "Other damage types are not changed.");
    public static final ConfigKey.Int SHOCKED_MAX_STAGES = new ConfigKey.Int(SERVER, SHOCK_SECTION, "shocked_max_stages", 5, 1, 255,
            "'Shocked' (all targets): highest stage.");
    public static final ConfigKey.Num SHOCKED_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "shocked_seconds", 8.0, 0.0, 600.0,
            "'Shocked' (all targets): duration in seconds. Every new shock adds a stage and refreshes the duration.",
            "0 turns the stages off.");
    public static final ConfigKey.Bool SLOW_ENABLED = new ConfigKey.Bool(SERVER, SHOCK_SECTION, "slow_enabled", true,
            "Bosses (#stormcaller:shock_resistant): slow the target briefly on a shock instead of stunning it.");
    public static final ConfigKey.Num SLOW_AMOUNT = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_amount", 0.5, 0.0, 1.0,
            "Bosses: movement speed reduction of the slow (0.5 = -50%).");
    public static final ConfigKey.Num SLOW_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_seconds", 1.0, 0.0, 60.0,
            "Bosses: duration of the slow, in seconds.");
    public static final ConfigKey.Num SLOW_COOLDOWN_SECONDS = new ConfigKey.Num(SERVER, SHOCK_SECTION, "slow_cooldown_seconds", 3.0, 0.0, 600.0,
            "Bosses: after a slow ends, the same target cannot be slowed again for this many seconds.",
            "Stages of 'Shocked' still stack in that time.");

    public static final String RICOCHET_SECTION = "ricochet";
    public static final ConfigKey.Bool RICOCHET_FIX_ALL_SPELLS = new ConfigKey.Bool(SERVER, RICOCHET_SECTION, "fix_ricochet_all_spells", false,
            "Apply the ricochet fix to the projectiles of all spells, also those of other mods.",
            "Up to 0.2.0 this key was called fix_all_spells; an old value is taken over once.");
    /** Name of {@link #RICOCHET_FIX_ALL_SPELLS} up to 0.2.0 (renamed in 0.3.0); an old value is taken over once. */
    public static final String RICOCHET_FIX_ALL_SPELLS_OLD_KEY = "fix_all_spells";

    public static final String TRADES_SECTION = "trades";
    public static final ConfigKey.Bool TRADES_WIZARD_MERCHANT = new ConfigKey.Bool(SERVER, TRADES_SECTION, "wizard_merchant", true,
            "The Wizard Merchant of Wizards also offers Lightning items, like the other schools: Lightning Rune",
            "(level 1), Lightning Wand (level 2), enchanted Lightning Staff (level 5). false: no Lightning offers,",
            "the merchant picks from the offers of the other schools only. Applies to offers rolled from now on;",
            "merchants keep the offers they already have.");

    public static final String SKILL_TREE_SECTION = "skill_tree";
    /** "auto", "own_tab" or "class_tree". */
    public static final ConfigKey.Str SKILL_TREE_MODE = new ConfigKey.Str(SERVER, SKILL_TREE_SECTION, "mode", "class_tree",
            List.of("auto", "own_tab", "class_tree"),
            "Where the Stormcaller branch goes.",
            "class_tree: into the Class Skills tab of Skill Tree, next to the other classes, also with More RPG Classes -",
            "  Skill Tree (then into its circle).",
            "auto: like class_tree, but with More RPG Classes - Skill Tree installed into an own Stormcaller tab instead.",
            "own_tab: always into the own Stormcaller tab.",
            "If the branch cannot be added to the Class Skills tab (unknown layout, data errors), the own tab is used",
            "and the log says why; nodes taken in the Class Skills tab stay saved and come back after the fix.",
            "Changing this setting moves the branch: nodes taken in the old place are reset and their points can be",
            "spent again. Takes effect on /reload or restart.");
    public static final ConfigKey.Bool SKILL_TREE_WEAPON_SKILLS = new ConfigKey.Bool(SERVER, SKILL_TREE_SECTION, "weapon_skills", true,
            "Lightning Bolt nodes in the Weapon Skills tab of Skill Tree (one fixed node and a choice of two, like the",
            "staves of the other schools). Only without More RPG Classes - Skill Tree or with mode = class_tree (then in",
            "its Weapon Skills tab). Place and nodes are data: data/stormcaller/stormcaller_skill_tree/weapon_branch.json");
    /** "respace" or "gap". */
    public static final ConfigKey.Str SKILL_TREE_CLASS_TREE_LAYOUT = new ConfigKey.Str(SERVER, SKILL_TREE_SECTION, "class_tree_layout", "respace",
            List.of("respace", "gap"),
            "How the branch gets its place in the Class Skills tab.",
            "respace: all branches of the circle are spread out evenly again, the Stormcaller root sits on the same",
            "  circle as the others (all branches move a little further out if needed). Only positions change.",
            "gap: the other branches stay where they are, the Stormcaller branch starts further out between two of them.",
            "respace falls back to gap if the circle is not regular. The place and the spacing are data:",
            "data/stormcaller/stormcaller_skill_tree/class_branch.json");
    public static final ConfigKey.Bool SKILL_TREE_CLASS_LOCK = new ConfigKey.Bool(SERVER, SKILL_TREE_SECTION, "class_lock", true,
            "Own Stormcaller tab only: a player with a class (root) in the Class Skills tab of Skill Tree cannot take",
            "the Stormcaller root, and the other way round. Players who already have both keep them.",
            "In the Class Skills tab itself only one class can be taken anyway.");

    public static final String BALL_LIGHTNING_SECTION = "ball_lightning";
    public static final ConfigKey.Int BALL_MAX_STAFF_BALLS = new ConfigKey.Int(SERVER, BALL_LIGHTNING_SECTION, "max_staff_balls", 3, 1, 10,
            "Most balls of the Stormbringer Staff (spell stormcaller:ball_lightning_staff) one player can have at",
            "once. Each staff ball lives its full time; when the limit is reached, casting again ends the oldest",
            "staff ball. The ball of the Caged Ball Lightning relic counts on its own (always one at most).");

    public static final String STORED_CHARGE_SECTION = "stored_charge";
    public static final ConfigKey.Int STORED_CHARGE_MAX = new ConfigKey.Int(SERVER, STORED_CHARGE_SECTION, "max_charges", 5, 1, 50,
            "Charges for a full staff (stages of the effect 'Stored Charge').");
    public static final ConfigKey.Int STORED_CHARGE_EXTRA_RICOCHETS = new ConfigKey.Int(SERVER, STORED_CHARGE_SECTION, "extra_ricochets", 2, 0, 20,
            "Extra ricochets of the discharging Lightning Bolt (added to the ricochets of the spell and its modifiers).");
    public static final ConfigKey.Num STORED_CHARGE_DECAY_SECONDS = new ConfigKey.Num(SERVER, STORED_CHARGE_SECTION, "decay_seconds", 15.0, 1.0, 600.0,
            "The whole charge is lost this many seconds after the last hit that charged it (also a full one).");
    public static final ConfigKey.Num STORED_CHARGE_SHOCK_CHANCE = new ConfigKey.Num(SERVER, STORED_CHARGE_SECTION, "discharge_shock_chance", 1.0, 0.0, 1.0,
            "Base shock chance of every hit of the discharging Lightning Bolt (1.0 = always shocks; bosses are",
            "slowed instead of stunned, as with every shock). Replaces the base chance of the spell for those hits.");
    public static final ConfigKey.Bool STORED_CHARGE_DISCHARGE_HITS_CHARGE = new ConfigKey.Bool(SERVER, STORED_CHARGE_SECTION, "discharge_hits_charge", false,
            "true: the hits of the discharging Lightning Bolt charge the staff again (in groups of 5 or more enemies it",
            "is full again right away). false: they give no charge, the staff fills only through later hits.");

    /** The file: sections in the order of the old TOML file, keys in the order above. */
    public static final ConfigSpec SPEC = new ConfigSpec("server", SERVER,
            List.of(
                    "Server config of Stormcaller. On a server, the file of the server counts; it is sent to every player.",
                    "Changes take effect on /reload, the section wizards_tier_one on the next server start.",
                    "Every section explains its values in its _comment, with default and range. Stormcaller writes the _comment entries anew on every load.",
                    "A value out of range is set to the nearest allowed value. An unknown choice or a value of the wrong type gets the default."
                            + " Unknown keys are removed. Each of these is a warning in the log, and the file as it was is kept as server.json.bak.",
                    "If this file is not valid JSON, Stormcaller does not change it, uses the defaults and reports it in the log and to operators in the chat."),
            List.of(
                    new ConfigSpec.Section(WIZARDS_TIER_ONE_SECTION, true,
                            "Lightning values for the tier 1 equipment of Wizards (Wizard Robe and Wizard Staff).",
                            "They are added to the item attributes that Spell Engine keeps for these items. If",
                            "config/wizards/equipment_v2.json already gives an item spell_power:lightning, that entry wins",
                            "and nothing is counted twice.",
                            "Changes need a server restart."),
                    new ConfigSpec.Section(SHOCK_SECTION, false,
                            "Shock: a hit with spell_power:lightning damage may shock the target. One roll per hit.",
                            "Stormcaller spells: base chance of the spell (shock impact in the spell JSON, e.g. stormcaller:shock/15)",
                            "plus the shock chance (stormcaller:shock_chance) of the caster, at most 100%.",
                            "Lightning damage of other mods: only the shock chance. For summons the shock chance of the owner counts.",
                            "Every shock gives one stage of stormcaller:shocked (more lightning damage taken) to every target.",
                            "On top, normal targets are stunned (spell_engine:stun), targets in #stormcaller:shock_resistant (bosses)",
                            "are slowed briefly instead. Targets in #stormcaller:shock_immune get nothing."),
                    new ConfigSpec.Section(RICOCHET_SECTION, false,
                            "Ricochet fix: Spell Engine moves a projectile a full step right after it ricochets, without a hit",
                            "check, so fast projectiles fly through the next target. The fix keeps the projectile in place for",
                            "that one tick. It also looks for the next target around the target that was hit, not around the",
                            "projectile (which is still up to one step in front of it), so the full ricochet range counts in",
                            "every direction, and its hit check skips the targets it has already hit (otherwise one of them",
                            "can hide the next target). It always applies to the spells in #stormcaller:fx/ricochet_fix."),
                    new ConfigSpec.Section(TRADES_SECTION, false,
                            "Villager trades."),
                    new ConfigSpec.Section(SKILL_TREE_SECTION, false,
                            "Stormcaller skills (only with Skill Tree (RPG Series) installed)."),
                    new ConfigSpec.Section(BALL_LIGHTNING_SECTION, false,
                            "Ball Lightning. Chance, cooldown, damage and shock chance are in the spell files (data pack),",
                            "movement, lifetime, pulse, range and target count in config/stormcaller/trinkets.json."),
                    new ConfigSpec.Section(STORED_CHARGE_SECTION, false,
                            "Stored Charge, the passive of the Amber Lightning Staff (main hand). Every hit of an active",
                            "lightning spell with damage gives one charge (at most one per tick; the trigger is in the spell",
                            "file stormcaller:stored_charge). At full charge the next Lightning Bolt cast with the staff",
                            "discharges: it ricochets to more targets and its hits shock. Then the charge is empty.")),
            List.of(
                    WIZARDS_TIER_ONE_ENABLED, WIZARD_ROBE_LIGHTNING, WIZARD_STAFF_LIGHTNING,
                    SHOCK_STUN_SECONDS, NOVA_STUN_SECONDS, SHOCK_STUN_PAUSE_SECONDS, SHOCK_STUN_PLAYERS, SHOCKED_DAMAGE_PER_STAGE,
                    SHOCKED_MAX_STAGES, SHOCKED_SECONDS, SLOW_ENABLED, SLOW_AMOUNT, SLOW_SECONDS, SLOW_COOLDOWN_SECONDS,
                    RICOCHET_FIX_ALL_SPELLS,
                    TRADES_WIZARD_MERCHANT,
                    SKILL_TREE_MODE, SKILL_TREE_WEAPON_SKILLS, SKILL_TREE_CLASS_TREE_LAYOUT, SKILL_TREE_CLASS_LOCK,
                    BALL_MAX_STAFF_BALLS,
                    STORED_CHARGE_MAX, STORED_CHARGE_EXTRA_RICOCHETS, STORED_CHARGE_DECAY_SECONDS, STORED_CHARGE_SHOCK_CHANCE,
                    STORED_CHARGE_DISCHARGE_HITS_CHARGE),
            Map.of(RICOCHET_SECTION + "." + RICOCHET_FIX_ALL_SPELLS_OLD_KEY, RICOCHET_FIX_ALL_SPELLS));

    private StormcallerConfig() {}

    /** Value of a config entry (on a client of a remote server: the value the server sent). */
    public static boolean get(ConfigKey.Bool key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry (on a client of a remote server: the value the server sent). */
    public static int get(ConfigKey.Int key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry (on a client of a remote server: the value the server sent). */
    public static double get(ConfigKey.Num key) {
        return Services.CONFIG.get(key);
    }

    /** Value of a config entry (on a client of a remote server: the value the server sent). */
    public static String get(ConfigKey.Str key) {
        return Services.CONFIG.get(key);
    }
}
