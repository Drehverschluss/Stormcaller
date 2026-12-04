package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.config.TomlMigration;
import com.drehverschluss.stormcaller.platform.ForgeMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Forge entry: hands the mod bus to the Forge services, takes over the old TOML config (once; per-world files at server
 * start), starts the common part and on the client the client part. Forge 1.20.1 has no client-only {@code @Mod} class:
 * {@link StormcallerForgeClient} is started through {@code DistExecutor}.
 */
@Mod(Stormcaller.MODID)
public class StormcallerForge {
    public StormcallerForge() {
        // Forge 1.20.1: no constructor injection, the mod bus comes from the loading context
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeMod.init(modEventBus, ModLoadingContext.get().getActiveContainer());
        TomlMigration.server();
        // per-world file of Forge 1.20.1: before the common part reads server.json again at the server start
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ServerAboutToStartEvent.class,
                event -> TomlMigration.world(event.getServer()));
        Stormcaller.init();
        modEventBus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class,
                event -> event.enqueueWork(Stormcaller::commonSetup));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> StormcallerForgeClient.init(modEventBus));
        Stormcaller.logLoaded();
    }
}
