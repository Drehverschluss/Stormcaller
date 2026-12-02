package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.config.ConfigKey;
import com.drehverschluss.stormcaller.config.StormcallerConfigSpec;
import com.drehverschluss.stormcaller.fx.client.StormcallerClientConfigSpec;
import com.drehverschluss.stormcaller.platform.services.IConfigHelper;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Values from the two {@link ModConfigSpec}s (server: synced to the clients by NeoForge). */
public class NeoForgeConfigHelper implements IConfigHelper {
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(ConfigKey<T> key) {
        boolean server = key.type() == ConfigKey.Type.SERVER;
        ModConfigSpec spec = server ? StormcallerConfigSpec.SPEC : StormcallerClientConfigSpec.SPEC;
        ModConfigSpec.ConfigValue<T> value = (ModConfigSpec.ConfigValue<T>) (server
                ? StormcallerConfigSpec.value(key) : StormcallerClientConfigSpec.VALUES.get(key));
        if (value == null) {
            throw new IllegalArgumentException("Stormcaller config: no entry for " + key);
        }
        return spec.isLoaded() ? value.get() : value.getDefault();
    }
}
