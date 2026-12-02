package com.drehverschluss.stormcaller.config;

import net.neoforged.fml.config.IConfigSpec;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

import static com.drehverschluss.stormcaller.config.StormcallerConfig.*;

/**
 * The file of the server config of Stormcaller ({@code config/stormcaller-server.toml}) as a NeoForge
 * {@link ModConfigSpec}: comments, ranges and allowed values. Names and defaults come from the keys in
 * {@link StormcallerConfig} (common), which also reads the values.
 * <p>
 * SERVER type on purpose: NeoForge syncs it to every client on login, so item tooltips on the client show the same
 * values the server uses for the real attributes.
 */
public final class StormcallerConfigSpec {
    public static final ModConfigSpec SPEC;
    /** The value of every key of {@link StormcallerConfig}. */
    static final Map<ConfigKey<?>, ModConfigSpec.ConfigValue<?>> VALUES = new IdentityHashMap<>();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Lightning values for the tier 1 equipment of Wizards (Wizard Robe and Wizard Staff).",
                        "They use the same modifier IDs as Spell Engine, so an entry for spell_power:lightning in",
                        "config/wizards/equipment_v2.json always wins and nothing is counted twice.",
                        "Changes need a server restart (players keep the old values until then).")
                .push(WIZARDS_TIER_ONE_SECTION);
        define(builder
                .comment("Add Lightning Spell Power to the Wizard Robe and the Wizard Staff.")
                .worldRestart(), WIZARDS_TIER_ONE_ENABLED);
        define(builder
                .comment("Lightning Spell Power per Wizard Robe piece (multiplier on base, 0.2 = +20%).")
                .worldRestart(), WIZARD_ROBE_LIGHTNING, 0.0, 10.0);
        define(builder
                .comment("Flat Lightning Spell Power on the Wizard Staff (main hand).")
                .worldRestart(), WIZARD_STAFF_LIGHTNING, 0.0, 1000.0);
        builder.pop();

        builder.comment("Shock: a hit with spell_power:lightning damage may shock the target. One roll per hit.",
                        "Stormcaller spells: base chance of the spell (shock impact in the spell JSON, e.g. stormcaller:shock/15)",
                        "plus the shock chance (stormcaller:shock_chance) of the caster, at most 100%.",
                        "Lightning damage of other mods: only the shock chance. For summons the shock chance of the owner counts.",
                        "Every shock gives one stage of stormcaller:shocked (more lightning damage taken) to every target.",
                        "On top, normal targets are stunned (spell_engine:stun), targets in #stormcaller:shock_resistant (bosses)",
                        "are slowed briefly instead. Targets in #stormcaller:shock_immune get nothing.")
                .push(SHOCK_SECTION);
        define(builder
                .comment("Stun duration of a shock on normal targets, in seconds."), SHOCK_STUN_SECONDS, 0.0, 60.0);
        define(builder
                .comment("Stun duration of Lightning Nova on normal targets, in seconds (it always shocks)."), NOVA_STUN_SECONDS, 0.0, 60.0);
        define(builder
                .comment("Pause after a stun from a shock, in seconds: when the stun of a target ends, shocks cannot stun",
                         "that target again for this long. The pause belongs to the target, so several attackers share it.",
                         "Shocks in that time still give a stage of 'Shocked', but no stun, and they do not lengthen a running stun.",
                         "Lightning Nova always stuns, also during the pause, and the pause starts again after its stun.",
                         "Stuns of other mods or commands are not changed and do not start the pause. 0 = no pause."),
                SHOCK_STUN_PAUSE_SECONDS, 0.0, 30.0);
        define(builder
                .comment("true: players are stunned like normal targets. false: players are slowed like bosses.",
                         "Players get the 'Shocked' stages either way."), SHOCK_STUN_PLAYERS);
        define(builder
                .comment("'Shocked' (all targets): extra lightning damage taken per stage (0.05 = +5%).",
                         "Other damage types are not changed."), SHOCKED_DAMAGE_PER_STAGE, 0.0, 10.0);
        define(builder
                .comment("'Shocked' (all targets): highest stage."), SHOCKED_MAX_STAGES, 1, 255);
        define(builder
                .comment("'Shocked' (all targets): duration in seconds. Every new shock adds a stage and refreshes the duration.",
                         "0 turns the stages off."), SHOCKED_SECONDS, 0.0, 600.0);
        define(builder
                .comment("Bosses (#stormcaller:shock_resistant): slow the target briefly on a shock instead of stunning it."), SLOW_ENABLED);
        define(builder
                .comment("Bosses: movement speed reduction of the slow (0.5 = -50%)."), SLOW_AMOUNT, 0.0, 1.0);
        define(builder
                .comment("Bosses: duration of the slow, in seconds."), SLOW_SECONDS, 0.0, 60.0);
        define(builder
                .comment("Bosses: after a slow ends, the same target cannot be slowed again for this many seconds.",
                         "Stages of 'Shocked' still stack in that time."), SLOW_COOLDOWN_SECONDS, 0.0, 600.0);
        builder.pop();

        builder.comment("Ricochet fix: Spell Engine moves a projectile a full step right after it ricochets, without a hit",
                        "check, so fast projectiles fly through the next target. The fix keeps the projectile in place for",
                        "that one tick. It also looks for the next target around the target that was hit, not around the",
                        "projectile (which is still up to one step in front of it), so the full ricochet range counts in",
                        "every direction, and its hit check skips the targets it has already hit (otherwise one of them",
                        "can hide the next target). It always applies to the spells in #stormcaller:fx/ricochet_fix.")
                .push(RICOCHET_SECTION);
        define(builder
                .comment("Apply the ricochet fix to the projectiles of all spells, also those of other mods.",
                         "Up to 0.2.0 this key was called fix_all_spells; an old value is taken over once."), RICOCHET_FIX_ALL_SPELLS);
        builder.pop();

        builder.comment("Villager trades.")
                .push(TRADES_SECTION);
        define(builder
                .comment("The Wizard Merchant of Wizards also offers Lightning items, like the other schools: Lightning Rune",
                         "(level 1), Lightning Wand (level 2), enchanted Lightning Staff (level 5). false: no Lightning offers,",
                         "the merchant picks from the offers of the other schools only. Applies to offers rolled from now on;",
                         "merchants keep the offers they already have."), TRADES_WIZARD_MERCHANT);
        builder.pop();

        builder.comment("Stormcaller skills (only with Skill Tree (RPG Series) installed).")
                .push(SKILL_TREE_SECTION);
        define(builder
                .comment("Where the Stormcaller branch goes.",
                         "class_tree: into the Class Skills tab of Skill Tree, next to the other classes, also with More RPG Classes -",
                         "  Skill Tree (then into its circle).",
                         "auto: like class_tree, but with More RPG Classes - Skill Tree installed into an own Stormcaller tab instead.",
                         "own_tab: always into the own Stormcaller tab.",
                         "If the branch cannot be added to the Class Skills tab (unknown layout, data errors), the own tab is used",
                         "and the log says why; nodes taken in the Class Skills tab stay saved and come back after the fix.",
                         "Changing this setting moves the branch: nodes taken in the old place are reset and their points can be",
                         "spent again. Takes effect on /reload or restart."),
                // Arrays.asList: the check must accept null (List.of throws when a new config file is made)
                SKILL_TREE_MODE, Arrays.asList("auto", "own_tab", "class_tree"));
        define(builder
                .comment("Lightning Bolt nodes in the Weapon Skills tab of Skill Tree (one fixed node and a choice of two, like the",
                         "staves of the other schools). Only without More RPG Classes - Skill Tree or with mode = class_tree (then in",
                         "its Weapon Skills tab). Place and nodes are data: data/stormcaller/stormcaller_skill_tree/weapon_branch.json"),
                SKILL_TREE_WEAPON_SKILLS);
        define(builder
                .comment("How the branch gets its place in the Class Skills tab.",
                         "respace: all branches of the circle are spread out evenly again, the Stormcaller root sits on the same",
                         "  circle as the others (all branches move a little further out if needed). Only positions change.",
                         "gap: the other branches stay where they are, the Stormcaller branch starts further out between two of them.",
                         "respace falls back to gap if the circle is not regular. The place and the spacing are data:",
                         "data/stormcaller/stormcaller_skill_tree/class_branch.json"),
                SKILL_TREE_CLASS_TREE_LAYOUT, Arrays.asList("respace", "gap"));
        define(builder
                .comment("Own Stormcaller tab only: a player with a class (root) in the Class Skills tab of Skill Tree cannot take",
                         "the Stormcaller root, and the other way round. Players who already have both keep them.",
                         "In the Class Skills tab itself only one class can be taken anyway."), SKILL_TREE_CLASS_LOCK);
        builder.pop();

        builder.comment("Ball Lightning. Chance, cooldown, damage and shock chance are in the spell files (data pack),",
                        "movement, lifetime, pulse, range and target count in config/stormcaller/trinkets.json.")
                .push(BALL_LIGHTNING_SECTION);
        define(builder
                .comment("Most balls of the Stormbringer Staff (spell stormcaller:ball_lightning_staff) one player can have at",
                         "once. Each staff ball lives its full time; when the limit is reached, casting again ends the oldest",
                         "staff ball. The ball of the Caged Ball Lightning relic counts on its own (always one at most)."),
                BALL_MAX_STAFF_BALLS, 1, 10);
        builder.pop();

        builder.comment("Stored Charge, the passive of the Amber Lightning Staff (main hand). Every hit of an active",
                        "lightning spell with damage gives one charge (at most one per tick; the trigger is in the spell",
                        "file stormcaller:stored_charge). At full charge the next Lightning Bolt cast with the staff",
                        "discharges: it ricochets to more targets and its hits shock. Then the charge is empty.")
                .push(STORED_CHARGE_SECTION);
        define(builder
                .comment("Charges for a full staff (stages of the effect 'Stored Charge')."), STORED_CHARGE_MAX, 1, 50);
        define(builder
                .comment("Extra ricochets of the discharging Lightning Bolt (added to the ricochets of the spell and its modifiers)."),
                STORED_CHARGE_EXTRA_RICOCHETS, 0, 20);
        define(builder
                .comment("The whole charge is lost this many seconds after the last hit that charged it (also a full one)."),
                STORED_CHARGE_DECAY_SECONDS, 1.0, 600.0);
        define(builder
                .comment("Base shock chance of every hit of the discharging Lightning Bolt (1.0 = always shocks; bosses are",
                         "slowed instead of stunned, as with every shock). Replaces the base chance of the spell for those hits."),
                STORED_CHARGE_SHOCK_CHANCE, 0.0, 1.0);
        define(builder
                .comment("true: the hits of the discharging Lightning Bolt charge the staff again (in groups of 5 or more enemies it",
                         "is full again right away). false: they give no charge, the staff fills only through later hits."),
                STORED_CHARGE_DISCHARGE_HITS_CHARGE);
        builder.pop();

        SPEC = builder.build();
    }

    private StormcallerConfigSpec() {}

    /** The spec to register: {@link #SPEC} plus taking over the values of renamed keys from older files. */
    public static IConfigSpec registeredSpec() {
        return new MigratingConfigSpec(SPEC);
    }

    /** The entry of a server config key, null for an unknown key. */
    public static ModConfigSpec.ConfigValue<?> value(ConfigKey<?> key) {
        return VALUES.get(key);
    }

    private static void define(ModConfigSpec.Builder builder, ConfigKey.Bool key) {
        put(key, builder.define(key.name(), key.defaultValue().booleanValue()));
    }

    private static void define(ModConfigSpec.Builder builder, ConfigKey.Int key, int min, int max) {
        put(key, builder.defineInRange(key.name(), key.defaultValue().intValue(), min, max));
    }

    private static void define(ModConfigSpec.Builder builder, ConfigKey.Num key, double min, double max) {
        put(key, builder.defineInRange(key.name(), key.defaultValue().doubleValue(), min, max));
    }

    private static void define(ModConfigSpec.Builder builder, ConfigKey.Str key, List<String> allowed) {
        put(key, builder.defineInList(key.name(), key.defaultValue(), allowed));
    }

    /** Remembers the value of a key; the path in the file must be the one of the key. */
    static void put(ConfigKey<?> key, ModConfigSpec.ConfigValue<?> value) {
        if (!value.getPath().equals(key.path())) {
            throw new IllegalStateException("Stormcaller config: key " + key + " defined at " + value.getPath());
        }
        if (VALUES.put(key, value) != null) {
            throw new IllegalStateException("Stormcaller config: key " + key + " defined twice");
        }
    }
}
