package com.drehverschluss.stormcaller.platform.services;

import com.drehverschluss.stormcaller.config.ConfigKey;

/**
 * Reads the Stormcaller config (server and client file). Forge: the two {@code ForgeConfigSpec}s of the forge module.
 */
public interface IConfigHelper {
    /**
     * Current value of a key, or its default while the file is not loaded (e.g. the server config in the main menu). The
     * server values on a client of a remote server are the ones the server sent.
     */
    <T> T get(ConfigKey<T> key);
}
