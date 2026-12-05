package com.drehverschluss.stormcaller;

import com.drehverschluss.stormcaller.platform.FabricPlatformHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/**
 * Fabric entry: starts the common part, like {@code StormcallerForge} on Forge. There is no old TOML config to take over
 * on Fabric: server.json and client.json are created on the first start.
 * <p>
 * Fabric starts the mods in id order (in dev runs in random order), not after their dependencies: Stormcaller runs before
 * Wizards. Everything of Wizards that the common part needs is therefore looked up later:
 * <ul>
 *     <li>{@link Stormcaller#commonSetup()} (Forge: common setup, once all mods registered their content) runs once at
 *     the first server start, before all other listeners. During our own init the Wizards robes and staff do not exist
 *     yet, and Wizards Tier 1 would note an empty list for good.</li>
 *     <li>The robe sound is looked up when a robe is equipped, the trades are added at the server start.</li>
 * </ul>
 */
public class StormcallerFabric implements ModInitializer {
    private static boolean setupDone;

    @Override
    public void onInitialize() {
        Stormcaller.init();
        ServerLifecycleEvents.SERVER_STARTING.register(FabricPlatformHelper.EARLY, server -> commonSetupOnce());
        Stormcaller.logLoaded();
    }

    /**
     * {@link Stormcaller#commonSetup()} once per game: on a dedicated server at the first server start, on the client at
     * {@code CLIENT_STARTED} ({@code StormcallerFabricClient}); the integrated server of a single player world then skips it.
     */
    public static synchronized void commonSetupOnce() {
        if (!setupDone) {
            setupDone = true;
            Stormcaller.commonSetup();
        }
    }
}
