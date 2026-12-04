package com.drehverschluss.stormcaller.platform;

import com.drehverschluss.stormcaller.config.ConfigKey;
import com.drehverschluss.stormcaller.config.StormcallerConfigSpec;
import com.drehverschluss.stormcaller.fx.client.StormcallerClientConfigSpec;
import com.drehverschluss.stormcaller.platform.services.IConfigHelper;
import net.minecraftforge.common.ForgeConfigSpec;

/** Values from the two {@link ForgeConfigSpec}s (server: synced to the clients by Forge). */
public class ForgeConfigHelper implements IConfigHelper {
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(ConfigKey<T> key) {
        boolean server = key.type() == ConfigKey.Type.SERVER;
        ForgeConfigSpec spec = server ? StormcallerConfigSpec.SPEC : StormcallerClientConfigSpec.SPEC;
        ForgeConfigSpec.ConfigValue<T> value = (ForgeConfigSpec.ConfigValue<T>) (server
                ? StormcallerConfigSpec.value(key) : StormcallerClientConfigSpec.value(key));
        if (value == null) {
            throw new IllegalArgumentException("Stormcaller config: no entry for " + key);
        }
        return spec.isLoaded() ? value.get() : value.getDefault();
    }
}
