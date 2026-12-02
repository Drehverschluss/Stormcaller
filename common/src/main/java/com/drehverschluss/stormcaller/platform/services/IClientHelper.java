package com.drehverschluss.stormcaller.platform.services;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

/** Client side game events (only loaded on the client, see {@link com.drehverschluss.stormcaller.platform.ClientServices}). */
public interface IClientHelper {
    /** End of every client tick. */
    void onClientTickEnd(Runnable listener);

    /** World rendering, after the translucent blocks (NeoForge stage AFTER_TRANSLUCENT_BLOCKS). */
    void onLevelRenderAfterTranslucent(LevelRender listener);

    /** This client joined a server (also single player). */
    void onClientLoggingIn(Runnable listener);

    /** This client leaves a server. */
    void onClientLoggingOut(Runnable listener);

    /** The resources were reloaded (F3+T, resource packs changed, once at startup). Runs on the main thread. */
    void onResourcesReloaded(Runnable listener);

    @FunctionalInterface
    interface LevelRender {
        /**
         * @param pose        pose of the level render at that stage (view rotation)
         * @param partialTick partial tick of the game time
         */
        void render(PoseStack pose, Camera camera, float partialTick);
    }
}
