package com.drehverschluss.stormcaller.platform.services;

import com.drehverschluss.stormcaller.config.ConfigKey;

/** Reads the Stormcaller config (server and client file). */
public interface IConfigHelper {
    /**
     * Current value of a key, or its default while its file is not loaded (e.g. the server config in the main menu).
     * The server values on a client are the ones the server sent.
     */
    <T> T get(ConfigKey<T> key);
}
