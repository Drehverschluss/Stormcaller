package com.drehverschluss.stormcaller.client;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.config.ConfigProblems;
import com.drehverschluss.stormcaller.config.ServerConfigPayload;
import com.drehverschluss.stormcaller.config.StormcallerConfigs;
import com.drehverschluss.stormcaller.platform.ClientServices;
import net.minecraft.client.Minecraft;

/**
 * Client side of the config: reads {@code client.json} (at init and on every resource reload), takes the server values a
 * remote server sends and forgets them on leaving. Shows broken config files of this game in the chat when joining a
 * remote server; on a single player or LAN world the integrated server tells its owner instead.
 */
public final class ConfigClient {
    private ConfigClient() {}

    public static void init() {
        StormcallerConfigs.initClient();
        ClientServices.CLIENT.onResourcesReloaded(StormcallerConfigs::reloadClient);
        ServerConfigPayload.setClientHandler(payload -> {
            if (Minecraft.getInstance().isLocalServer()) {
                // single player / LAN host: the integrated server and this client read the same values
                Stormcaller.LOGGER.debug("Stormcaller config: server config from the integrated server, nothing to take over");
                return;
            }
            StormcallerConfigs.applyRemote(payload.json());
        });
        ClientServices.CLIENT.onClientLoggingIn(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.isLocalServer()) {
                return;
            }
            for (ConfigProblems.Problem problem : ConfigProblems.all()) {
                minecraft.gui.getChat().addMessage(problem.message());
            }
        });
        ClientServices.CLIENT.onClientLoggingOut(StormcallerConfigs::clearRemote);
    }
}
