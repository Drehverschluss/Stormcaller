package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.client.StormCloudRenderer;
import com.drehverschluss.stormcaller.client.StormElementalRenderer;
import com.drehverschluss.stormcaller.entity.StormcallerEntities;
import com.drehverschluss.stormcaller.fx.client.StoredChargeHud;
import com.drehverschluss.stormcaller.fx.client.StormbringerStaffRenderer;
import com.drehverschluss.stormcaller.fx.client.StormcallerClientConfigSpec;
import com.drehverschluss.stormcaller.shock.StormcallerEffects;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

// This class will not load on dedicated servers.
@Mod(value = Stormcaller.MODID, dist = Dist.CLIENT)
public class StormcallerNeoForgeClient {
    public StormcallerNeoForgeClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, StormcallerClientConfigSpec.SPEC);
        modEventBus.addListener(FMLClientSetupEvent.class, event -> {
            StormcallerClient.setup();
            event.enqueueWork(StormcallerClient::setupMainThread);
        });
        // Stormbringer Staff: 3D model with crystal arcs in the hand
        modEventBus.addListener(ModelEvent.RegisterAdditional.class, StormbringerStaffRenderer::registerModels);
        modEventBus.addListener(ModelEvent.ModifyBakingResult.class, StormbringerStaffRenderer::wrapModel);
        modEventBus.addListener(RegisterClientExtensionsEvent.class, StormbringerStaffRenderer::registerExtensions);
        // Stored Charge: number of charges on the HUD icon
        modEventBus.addListener(RegisterClientExtensionsEvent.class, event -> event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics graphics, int x, int y, float z, float alpha) {
                return StoredChargeHud.renderIcon(instance, graphics, x, y, alpha);
            }
        }, StormcallerEffects.STORED_CHARGE.value()));
        modEventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerEntityRenderer(StormcallerEntities.STORM_CLOUD, StormCloudRenderer::new);
            event.registerEntityRenderer(StormcallerEntities.STORM_ELEMENTAL, StormElementalRenderer::new);
            // the static field draws itself through server visuals (ring and arcs)
            event.registerEntityRenderer(StormcallerEntities.STATIC_FIELD, net.minecraft.client.renderer.entity.NoopRenderer::new);
            // the ball lightning is drawn by fx.client.BallLightningFx
            event.registerEntityRenderer(StormcallerEntities.BALL_LIGHTNING, net.minecraft.client.renderer.entity.NoopRenderer::new);
        });
        StormcallerClient.init();
    }
}
