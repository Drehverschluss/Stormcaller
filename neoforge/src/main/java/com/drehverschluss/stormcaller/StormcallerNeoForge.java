package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.config.StormcallerConfigSpec;
import com.drehverschluss.stormcaller.platform.NeoForgeMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/** NeoForge entry: hands the mod bus to the NeoForge services, registers the server config, starts the common part. */
@Mod(Stormcaller.MODID)
public class StormcallerNeoForge {
    public StormcallerNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeMod.init(modEventBus, modContainer);
        modContainer.registerConfig(ModConfig.Type.SERVER, StormcallerConfigSpec.registeredSpec());
        Stormcaller.init();
    }
}
