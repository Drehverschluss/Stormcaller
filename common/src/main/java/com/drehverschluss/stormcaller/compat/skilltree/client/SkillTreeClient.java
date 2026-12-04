package com.drehverschluss.stormcaller.compat.skilltree.client;

import com.drehverschluss.stormcaller.platform.Services;
import com.drehverschluss.stormcaller.Stormcaller;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.skill_tree_rpgs.utils.TranslationUtil;

/**
 * Tooltips of the Stormcaller skill nodes. Each definition has the description {@code {"skill_definition_id": id}},
 * Skill Tree resolves it through {@code TranslationUtil.resolvers} on the client:
 * <ul>
 *     <li>passives and spell nodes: description and details of their spell (tokens like {@code {damage}} are filled
 *     in by Spell Engine, the shock line comes from {@code ShockTooltips}),</li>
 *     <li>root and boosts: the attribute bonus; the root also shows the class lock.</li>
 * </ul>
 * Only loaded when Skill Tree is there.
 */
public final class SkillTreeClient {
    /** Bonus of the root and every boost, same as in definitions.json ({@code gen_phase5a_data.py}). */
    private static final double BOOST_VALUE = 0.01;
    private static final ResourceLocation LIGHTNING_POWER = new ResourceLocation("spell_power", "lightning");

    /** Spells of the nodes; the definition id is {@code stormcaller_<spell>} (definitions.json). */
    private static final List<String> SPELL_NODES = List.of(
            // passive 1, tier 2 (phase 5A)
            "forked_spark", "galvanic_rush",
            "improved_chain_lightning", "long_arc", "conductive_chain",
            "improved_lightning_nova", "thunderclap", "quick_discharge",
            // passive 2, tier 3, passive 3, tier 4 (phase 5B)
            "static_trap", "charged_roll",
            "improved_static_shield", "lasting_charge", "arc_retort",
            "improved_lightning_strike", "double_strike", "charged_ground",
            "eye_of_the_storm", "storm_ward",
            "improved_thunderstorm", "static_rain", "rolling_thunder",
            "improved_storm_elemental", "twin_storms", "chain_conductor",
            // Lightning Bolt nodes of the Weapon Skills tab (phase ST3)
            "weapon_lightning_root", "weapon_lightning_jump", "weapon_lightning_burst");
    /** Passives with the ROLL trigger: they only work with Combat Roll. */
    private static final Set<String> ROLL_NODES = Set.of("static_trap", "charged_roll");
    // Forge 1.20.1: the mod id of Combat Roll is "combatroll" (1.21.1: "combat_roll")
    private static final String COMBAT_ROLL = "combatroll";

    private SkillTreeClient() {}

    public static void init() {
        String prefix = Stormcaller.MODID + "_";
        TranslationUtil.resolvers.put(prefix + "root", () -> root());
        TranslationUtil.resolvers.put(prefix + "boost", () -> attributeLines());
        boolean combatRoll = Services.PLATFORM.isModLoaded(COMBAT_ROLL);
        for (String spell : SPELL_NODES) {
            ResourceLocation spellId = Stormcaller.id(spell);
            if (ROLL_NODES.contains(spell) && !combatRoll) {
                TranslationUtil.resolvers.put(prefix + spell, () -> {
                    List<Component> lines = new ArrayList<>(TranslationUtil.resolveSpellDetails(spellId));
                    lines.add(Component.translatable("skill." + Stormcaller.MODID + ".requires_combat_roll")
                            .withStyle(ChatFormatting.RED));
                    return lines;
                });
            } else {
                TranslationUtil.resolvers.put(prefix + spell, () -> TranslationUtil.resolveSpellDetails(spellId));
            }
        }
    }

    private static List<Component> root() {
        List<Component> lines = new ArrayList<>(attributeLines());
        // grey line: own tab with class lock, or the Class Skills tab (one class there anyway); red line: own tab only
        if (ClassLockClient.enabled() || ClassLockClient.classTree()) {
            lines.add(Component.translatable("skill." + Stormcaller.MODID + ".class_lock.info").withStyle(ChatFormatting.GRAY));
        }
        if (ClassLockClient.stormcallerBlocked()) {
            lines.add(Component.translatable("skill." + Stormcaller.MODID + ".class_lock.blocked").withStyle(ChatFormatting.RED));
        }
        return lines;
    }

    /**
     * "+1% Lightning Spell Power", in the same form as on items. Forge 1.20.1: Spell Engine has no accessor for the
     * vanilla tooltip line here (1.21.1: {@code ItemStackTooltipAccessor}), so the line is built like
     * {@code ItemStack.getTooltipLines} of 1.20.1 does it for a positive modifier: blue,
     * {@code attribute.modifier.plus.<operation>}, multipliers shown times 100.
     */
    private static List<Component> attributeLines() {
        LocalPlayer player = Minecraft.getInstance().player;
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.getOptional(LIGHTNING_POWER).orElse(null);
        if (player == null || attribute == null) {
            return List.of();
        }
        AttributeModifier.Operation operation = AttributeModifier.Operation.MULTIPLY_BASE;
        double shown = operation == AttributeModifier.Operation.ADDITION ? BOOST_VALUE : BOOST_VALUE * 100.0;
        return List.of(Component.translatable("attribute.modifier.plus." + operation.toValue(),
                        ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(shown), Component.translatable(attribute.getDescriptionId()))
                .withStyle(ChatFormatting.BLUE));
    }
}
