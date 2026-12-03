package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.client.StormCloudRenderer;
import com.drehverschluss.stormcaller.client.StormElementalRenderer;
import com.drehverschluss.stormcaller.entity.StormcallerEntities;
import com.drehverschluss.stormcaller.fx.client.StormbringerStaffModels;
import com.drehverschluss.stormcaller.fx.client.StoredChargeHudCheck;
import com.drehverschluss.stormcaller.platform.FabricNetworkHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Fabric client entry, like {@code StormcallerNeoForgeClient}: payload receivers, entity renderers, the Stormbringer Staff
 * model and the common client part. Fabric runs client entrypoints on the render thread after all main entrypoints, so
 * the client setup of NeoForge ({@code FMLClientSetupEvent}, also its main thread part) runs right here. The HUD icon of
 * Stored Charge comes from {@code mixin.fabric.client.GuiEffectIconMixin} (optional, see there).
 */
public class StormcallerFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // the payload types were registered by the main entry (both sides); the handlers run on the client thread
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
    }

    private static <T extends CustomPacketPayload> void registerReceiver(FabricNetworkHelper.Receiver<T> receiver) {
        ClientPlayNetworking.registerGlobalReceiver(receiver.type(), (payload, context) -> receiver.handler().accept(payload));
    }
}
