package com.drehverschluss.stormcaller;

import net.fabricmc.api.ModInitializer;

/**
 * Fabric entry: starts the common part, like {@code StormcallerNeoForge} on NeoForge. There is no old TOML config to take
 * over on Fabric.
 * <p>
 * Fabric starts the mods in id order (in dev runs in random order), not after their dependencies: Stormcaller runs before
 * Wizards. Everything of Wizards that the common init needs is therefore looked up lazily (robe sound: forward reference,
 * trades: at the server start).
 */
public class StormcallerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Stormcaller.init();
    }
}
