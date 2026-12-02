package com.drehverschluss.stormcaller.platform.services;

import com.drehverschluss.stormcaller.config.ConfigKey;

/**
 * Reads the Stormcaller config (server and client file). Every loader uses the same common implementation
 * ({@link com.drehverschluss.stormcaller.config.CommonConfigHelper}), listed in its {@code META-INF/services}.
 */
public interface IConfigHelper {
    /** Current value of a key. The server values on a client of a remote server are the ones the server sent. */
    <T> T get(ConfigKey<T> key);
}
