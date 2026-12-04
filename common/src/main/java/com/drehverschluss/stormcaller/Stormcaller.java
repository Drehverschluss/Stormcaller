package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.attribute.StormcallerAttributes;
import com.drehverschluss.stormcaller.compat.WizardMerchantTrades;
import com.drehverschluss.stormcaller.compat.WizardsTierOne;
import com.drehverschluss.stormcaller.compat.skilltree.ClassLockPayload;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTab;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTreeCompat;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTreePack;
import com.drehverschluss.stormcaller.compat.slots.SlotCompat;
import com.drehverschluss.stormcaller.config.ServerConfigPayload;
import com.drehverschluss.stormcaller.config.StormcallerConfigs;
import com.drehverschluss.stormcaller.entity.StormcallerEntities;
import com.drehverschluss.stormcaller.fx.FxSpellHooks;
import com.drehverschluss.stormcaller.fx.StormcallerFx;
import com.drehverschluss.stormcaller.item.StormcallerItems;
import com.drehverschluss.stormcaller.platform.Services;
import com.drehverschluss.stormcaller.shock.ShockHandler;
import com.drehverschluss.stormcaller.shock.StormcallerEffects;
import com.drehverschluss.stormcaller.spell.NearestTarget;
import com.drehverschluss.stormcaller.spell.SkillMechanics;
import com.drehverschluss.stormcaller.spell.StaticShield;
import com.drehverschluss.stormcaller.spell.StoredCharge;
import com.drehverschluss.stormcaller.trinket.BallLightning;
import com.drehverschluss.stormcaller.trinket.StormcallerTrinkets;
import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Common entry of Stormcaller: id, logger and the start of all parts, in a fixed order. The loader module calls
 * {@link #init()} from its mod class (Forge: {@code StormcallerForge}) after taking over old config files, then the client
 * part, then {@link #logLoaded()}; {@link #commonSetup()} once the registries are filled (Forge: common setup, main thread).
 */
public final class Stormcaller {
    public static final String MODID = "stormcaller";
    public static final Logger LOGGER = LogUtils.getLogger();

    private Stormcaller() {}

    public static void init() {
        // first: server.json (the loader module has taken over old config files before)
        StormcallerConfigs.init();
        StormcallerAttributes.register();
        StormcallerEffects.register();
        StormcallerItems.init();
        StormcallerTrinkets.init();
        Services.REGISTRY.onRegister(Registries.CREATIVE_MODE_TAB, StormcallerItems::registerTab);
        Services.REGISTRY.onRegister(Registries.ITEM, StormcallerItems::registerItems);
        Services.REGISTRY.onRegister(Registries.MOB_EFFECT, StaticShield::registerEffects);
        Services.REGISTRY.onRegister(Registries.MOB_EFFECT, StormcallerTrinkets::registerEffects);
        Services.REGISTRY.onRegister(Registries.ENTITY_TYPE, StormcallerEntities::registerEntities);
        StaticShield.init();
        // Lightning Spell Power of the Wizards tier 1 equipment: written into the item modifiers of Spell Engine
        // (WizardsTierOne) at every server start, after server.json was read again (StormcallerConfigs.init above); a
        // tick catches value changes without a server start (values sent by a remote server; client tick: StormcallerClient)
        Services.EVENTS.onServerAboutToStart(server -> WizardsTierOne.apply());
        Services.EVENTS.onServerTickEnd(server -> WizardsTierOne.onTick());
        WizardMerchantTrades.register();
        ShockHandler.register();
        StormcallerFx.registerPayloads();
        // class lock message: always registered (same message ids on client and server), like the payload on 1.21.1
        ClassLockPayload.register();
        // the values of server.json for the clients: message id 3, after the messages of 0.4.1+1.20.1
        ServerConfigPayload.register();
        FxSpellHooks.register();
        NearestTarget.init();
        BallLightning.init();
        StoredCharge.init();
        SkillMechanics.init();
        if (SkillTab.enabled()) {
            // Stormcaller skill tab: built-in data pack, respec, class lock (Skill Tree classes only behind this check)
            SkillTreePack.register();
            SkillTreeCompat.init();
        }
    }

    /** After the client part: the line in the log with the optional parts. */
    public static void logLoaded() {
        LOGGER.info("Stormcaller {} loaded (rings, amulets and relics: {}, skill tab: {})",
                Services.PLATFORM.modVersion(), SlotCompat.isLoaded() ? "on" : "off, needs " + SlotCompat.modName(),
                SkillTab.enabled() ? "on" : "off, needs Skill Tree");
    }

    /**
     * Once all registries are filled, on the main thread: the lightning entries of the Wizards tier 1 equipment with the
     * values of server.json (main menu, tooltips before joining a world), Eye of the Storm, the skill tab.
     */
    public static void commonSetup() {
        WizardsTierOne.apply();
        SkillMechanics.commonSetup();
        if (SkillTab.enabled()) {
            SkillTreeCompat.commonSetup();
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    /**
     * Fixed UUID for an attribute modifier (Forge 1.20.1 identifies modifiers by UUID, 1.21.1 by id). Derived from the
     * modifier id of the 1.21.1 version, so it is the same in every world and on every start.
     */
    public static UUID uuid(String modifierId) {
        return UUID.nameUUIDFromBytes((MODID + ":" + modifierId).getBytes(StandardCharsets.UTF_8));
    }
}
