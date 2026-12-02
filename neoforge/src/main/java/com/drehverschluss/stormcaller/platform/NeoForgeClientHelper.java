package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.platform.services.IClientHelper;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client events on the NeoForge game bus. */
public class NeoForgeClientHelper implements IClientHelper {
    @Override
    public void onClientTickEnd(Runnable listener) {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> listener.run());
    }

    @Override
    public void onLevelRenderAfterTranslucent(LevelRender listener) {
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, event -> {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                return;
            }
            listener.render(event.getPoseStack(), event.getCamera(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
        });
    }

    @Override
    public void onClientLoggingIn(Runnable listener) {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> listener.run());
    }

    @Override
    public void onClientLoggingOut(Runnable listener) {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> listener.run());
    }

    @Override
    public void onResourcesReloaded(Runnable listener) {
        NeoForgeMod.modBus().addListener(RegisterClientReloadListenersEvent.class,
                event -> event.registerReloadListener((ResourceManagerReloadListener) manager -> listener.run()));
    }
}
