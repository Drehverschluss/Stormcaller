package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.client.StormCloudRenderer;
import com.drehverschluss.stormcaller.client.StormElementalRenderer;
import com.drehverschluss.stormcaller.entity.StormcallerEntities;
import com.drehverschluss.stormcaller.fx.client.StormbringerStaffModels;
import com.drehverschluss.stormcaller.fx.client.StoredChargeHudCheck;
import com.drehverschluss.stormcaller.platform.FabricNetworkHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.renderer.entity.NoopRenderer;

/**
 * Fabric client entry, like {@code StormcallerForgeClient}: packet receivers, entity renderers, the Stormbringer Staff
 * model and the common client part. Fabric runs the client entrypoints on the render thread after all main entrypoints
 * (inside the {@code Minecraft} constructor, before the first resource load), so the client setup of Forge
 * ({@code FMLClientSetupEvent}, also its main thread part) runs right here. The HUD icon of Stored Charge comes from
 * {@code mixin.fabric.client.GuiEffectIconMixin} (optional, see there).
 * <p>
 * {@link Stormcaller#commonSetup()} runs once at {@code CLIENT_STARTED}, before the main menu: then all mods are started
 * (Fabric starts them in id order, Stormcaller before Wizards), and tooltips in the main menu and in the world list already
 * show the Wizards tier 1 values. The integrated server of a single player world does not run it again
 * ({@link StormcallerFabric#commonSetupOnce()}).
 */
public class StormcallerFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // one channel per packet (FabricNetworkHelper); Fabric API calls the handler on the network thread, so the packet
        // is read there and handled on the client main thread, like Forge's consumerMainThread
        for (FabricNetworkHelper.Receiver<?> receiver : FabricNetworkHelper.CLIENT_RECEIVERS) {
            registerReceiver(receiver);
        }
        EntityRendererRegistry.register(StormcallerEntities.STORM_CLOUD, StormCloudRenderer::new);
        EntityRendererRegistry.register(StormcallerEntities.STORM_ELEMENTAL, StormElementalRenderer::new);
        // the static field draws itself through server visuals (ring and arcs)
        EntityRendererRegistry.register(StormcallerEntities.STATIC_FIELD, NoopRenderer::new);
        // the ball lightning is drawn by fx.client.BallLightningFx
        EntityRendererRegistry.register(StormcallerEntities.BALL_LIGHTNING, NoopRenderer::new);
        // Stormbringer Staff: 3D model
        StormbringerStaffModels.register();
        StormcallerClient.init();
        StormcallerClient.setup();
        StormcallerClient.setupMainThread();
        // the optional HUD hook (stormcaller.fabric.client.mixins.json): one WARN line if it is missing
        HudRenderCallback.EVENT.register((graphics, delta) -> StoredChargeHudCheck.afterHud());
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> StormcallerFabric.commonSetupOnce());
    }

    private static <T> void registerReceiver(FabricNetworkHelper.Receiver<T> receiver) {
        ClientPlayNetworking.registerGlobalReceiver(receiver.id(), (client, handler, buf, responseSender) -> {
            T packet = receiver.read().apply(buf);
            client.execute(() -> receiver.handler().accept(packet));
        });
    }
}
