package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.config.TomlMigration;
import com.drehverschluss.stormcaller.platform.NeoForgeMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/** NeoForge entry: hands the mod bus to the NeoForge services, takes over the old TOML config once, starts the common part. */
@Mod(Stormcaller.MODID)
public class StormcallerNeoForge {
    public StormcallerNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeMod.init(modEventBus, modContainer);
        TomlMigration.server();
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event -> TomlMigration.warnWorldOverride(event.getServer()));
        Stormcaller.init();
    }
}
