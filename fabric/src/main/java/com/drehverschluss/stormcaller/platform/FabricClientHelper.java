package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.services.IClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Client events through Fabric API, at the places of the NeoForge events:
 * <ul>
 *   <li>tick: {@code END_CLIENT_TICK} (end of {@code Minecraft#tick}, like {@code ClientTickEvent.Post})</li>
 *   <li>level render: {@code WorldRenderEvents.AFTER_TRANSLUCENT}. NeoForge's stage {@code AFTER_TRANSLUCENT_BLOCKS} runs
 *   at the end of {@code renderSectionLayer(translucent)}, before tripwire and particles; Fabric's event runs a little
 *   later, after tripwire and particles, right before the clouds (the only Fabric API event after the translucent
 *   terrain; a mixin into {@code renderSectionLayer} would not run with Sodium, which replaces it). Both give the same
 *   frame state: model view stack with the view rotation, pose stack without it (NeoForge passes a new pose stack),
 *   same camera and game time partial tick.</li>
 *   <li>login/logout: {@code ClientPlayConnectionEvents.JOIN} / {@code DISCONNECT}</li>
 *   <li>resource reload: a synchronous reload listener of the client resources, like NeoForge's
 *   {@code RegisterClientReloadListenersEvent} (after the vanilla listeners, main thread)</li>
 * </ul>
 */
public class FabricClientHelper implements IClientHelper {
    private static int reloadListeners;

    @Override
    public void onClientTickEnd(Runnable listener) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> listener.run());
    }

    @Override
    public void onLevelRenderAfterTranslucent(LevelRender listener) {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> listener.render(new PoseStack(), context.camera(),
                context.tickCounter().getGameTimeDeltaPartialTick(false)));
    }

    @Override
    public void onClientLoggingIn(Runnable listener) {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> listener.run());
    }

    @Override
    public void onClientLoggingOut(Runnable listener) {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> listener.run());
    }

    @Override
    public void onResourcesReloaded(Runnable listener) {
        ResourceLocation id = Stormcaller.id("reload_" + reloadListeners++);
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return id;
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                listener.run();
            }
        });
    }
}
