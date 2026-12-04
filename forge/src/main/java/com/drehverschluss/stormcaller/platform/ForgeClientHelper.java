package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IClientHelper;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Client events of Forge (game bus, the reload listener on the mod bus). Only loaded on the client. */
public class ForgeClientHelper implements IClientHelper {
    @Override
    public void onClientTickEnd(Runnable listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, event -> {
            if (event.phase == TickEvent.Phase.END) {
                listener.run();
            }
        });
    }

    @Override
    public void onLevelRenderAfterTranslucent(LevelRender listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, RenderLevelStageEvent.class, event -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                listener.render(event.getPoseStack(), event.getCamera(), event.getPartialTick());
            }
        });
    }

    @Override
    public void onClientLoggingIn(Runnable listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ClientPlayerNetworkEvent.LoggingIn.class,
                event -> listener.run());
    }

    @Override
    public void onClientLoggingOut(Runnable listener) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ClientPlayerNetworkEvent.LoggingOut.class,
                event -> listener.run());
    }

    @Override
    public void onResourcesReloaded(Runnable listener) {
        ForgeMod.modBus().addListener(EventPriority.NORMAL, false, RegisterClientReloadListenersEvent.class,
                event -> event.registerReloadListener((ResourceManagerReloadListener) manager -> listener.run()));
    }
}
