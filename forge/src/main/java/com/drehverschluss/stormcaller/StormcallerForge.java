package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.compat.WizardsTierOne;
import com.drehverschluss.stormcaller.config.StormcallerConfigSpec;
import com.drehverschluss.stormcaller.platform.ForgeMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Forge entry: hands the mod bus to the Forge services, registers the server config, starts the common part and on the
 * client the client part. Forge 1.20.1 has no client-only {@code @Mod} class: {@link StormcallerForgeClient} is started
 * through {@code DistExecutor}.
 */
@Mod(Stormcaller.MODID)
public class StormcallerForge {
    public StormcallerForge() {
        // Forge 1.20.1: no constructor injection, the mod bus and the config registration come from the loading contexts
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeMod.init(modEventBus, ModLoadingContext.get().getActiveContainer());
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, StormcallerConfigSpec.registeredSpec());
        // Lightning Spell Power of the Wizards tier 1 equipment: written again whenever the server config loads, reloads
        // or its values change (WizardsTierOne)
        modEventBus.addListener(EventPriority.NORMAL, false, ModConfigEvent.Loading.class, StormcallerForge::onConfig);
        modEventBus.addListener(EventPriority.NORMAL, false, ModConfigEvent.Reloading.class, StormcallerForge::onConfig);
        Stormcaller.init();
        modEventBus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class,
                event -> event.enqueueWork(Stormcaller::commonSetup));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> StormcallerForgeClient.init(modEventBus));
        Stormcaller.logLoaded();
    }

    /** Mod bus: server config loaded or reloaded. */
    private static void onConfig(ModConfigEvent event) {
        if (event.getConfig().getType() == ModConfig.Type.SERVER && event.getConfig().getModId().equals(Stormcaller.MODID)) {
            WizardsTierOne.apply();
        }
    }
}
