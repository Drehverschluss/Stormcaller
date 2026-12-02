package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.platform.services.IConfigHelper;

/**
 * The config service, the same on every loader: values from {@code config/stormcaller/server.json} and
 * {@code client.json} ({@link StormcallerConfigs}). Each loader module lists this class in
 * {@code META-INF/services/...IConfigHelper}.
 */
public class CommonConfigHelper implements IConfigHelper {
    @Override
    public <T> T get(ConfigKey<T> key) {
        return StormcallerConfigs.get(key);
    }
}
