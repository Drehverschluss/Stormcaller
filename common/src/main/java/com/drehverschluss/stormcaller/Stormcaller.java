package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.config.StormcallerConfigs;
import com.drehverschluss.stormcaller.attribute.StormcallerAttributes;
import com.drehverschluss.stormcaller.compat.WizardMerchantTrades;
import com.drehverschluss.stormcaller.compat.WizardsTierOne;
import com.drehverschluss.stormcaller.compat.skilltree.ClassLockPayload;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTab;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTreeCompat;
import com.drehverschluss.stormcaller.compat.skilltree.SkillTreePack;
import com.drehverschluss.stormcaller.compat.slots.SlotCompat;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Common entry of Stormcaller: id, logger and the start of all parts, in a fixed order. The loader module calls
 * {@link #init()} from its mod class (NeoForge: {@code StormcallerNeoForge}) after taking over old config files.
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
        // runs before other mods: sorts the lightning line in before they append theirs (WizardsTierOne)
        Services.EVENTS.onItemAttributeModifiers(WizardsTierOne::modify);
        WizardMerchantTrades.register();
        ShockHandler.register();
        StormcallerFx.registerPayloads();
        ClassLockPayload.register();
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
        LOGGER.info("Stormcaller {} loaded (rings, amulets and relics: {}, skill tab: {})",
                Services.PLATFORM.modVersion(), SlotCompat.isLoaded() ? "on" : "off, needs " + SlotCompat.modName(),
                SkillTab.enabled() ? "on" : "off, needs Skill Tree");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
