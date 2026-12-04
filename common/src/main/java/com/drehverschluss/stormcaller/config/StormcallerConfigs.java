package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.fx.client.StormcallerClientConfig;
import com.drehverschluss.stormcaller.platform.Services;
import com.google.gson.JsonParser;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/**
 * The values of {@code config/stormcaller/server.json} and {@code client.json} in effect right now, and when they are
 * read again.
 * <ul>
 *     <li>{@code server.json}: at mod init (both sides; creates the file), at every server or world start if the file
 *     changed, and on {@code /reload} (before Pufferfish's Skills reads its skills, so {@code skill_tree.mode} applies
 *     at once). Restart sections ({@code wizards_tier_one}) keep their value from the server start on
 *     {@code /reload}. After a reload all players get the values ({@link ServerConfigPayload}), on login the joining
 *     player.</li>
 *     <li>On a client of a remote server the values the server sent count, until it leaves.</li>
 *     <li>{@code client.json}: at client init and whenever the resources are reloaded (F3+T).</li>
 * </ul>
 * A file that is not valid JSON is left as it is: at a start the defaults apply, on a reload the values before stay.
 */
public final class StormcallerConfigs {
    private static final JsonConfigFile SERVER_FILE = new JsonConfigFile(StormcallerConfig.SPEC);
    private static final JsonConfigFile CLIENT_FILE = new JsonConfigFile(StormcallerClientConfig.SPEC);

    private static volatile ConfigValues server = ConfigValues.defaults(StormcallerConfig.SPEC);
    /** Values the remote server sent (client only), null without one. */
    private static volatile ConfigValues remote;
    private static volatile ConfigValues client = ConfigValues.defaults(StormcallerClientConfig.SPEC);

    private StormcallerConfigs() {}

    /** Value of a key: server values on a remote client are the ones the server sent. */
    public static <T> T get(ConfigKey<T> key) {
        if (key.type() == ConfigKey.Type.CLIENT) {
            return client.get(key);
        }
        ConfigValues fromServer = remote;
        return (fromServer != null ? fromServer : server).get(key);
    }

    public static JsonConfigFile serverFile() {
        return SERVER_FILE;
    }

    public static JsonConfigFile clientFile() {
        return CLIENT_FILE;
    }

    /**
     * Mod init (both sides), first thing: reads server.json and registers the reload points. The sync packet is
     * registered later ({@link ServerConfigPayload#register}), after the older packets, so their message ids stay.
     */
    public static void init() {
        loadServer(false);
        Services.EVENTS.onServerAboutToStart(s -> {
            if (SERVER_FILE.changedSinceLoad()) {
                loadServer(false);
            }
        });
        Services.EVENTS.onDatapackReloadedEarly(s -> {
            loadServer(true);
            ServerConfigPayload payload = payload();
            for (ServerPlayer player : s.getPlayerList().getPlayers()) {
                Services.NETWORK.sendToPlayer(player, payload);
            }
            ConfigProblems.tellOperators(s);
        });
        Services.EVENTS.onPlayerLoggedIn(player -> {
            Services.NETWORK.sendToPlayer(player, payload());
            ConfigProblems.tellIfOperator(player);
        }, false);
    }

    /** @param reload true: {@code /reload} (restart sections stay, a broken file keeps the values in effect) */
    private static void loadServer(boolean reload) {
        ConfigSpec spec = StormcallerConfig.SPEC;
        ConfigValues before = server;
        ConfigValues now;
        boolean broke = false;
        JsonConfigFile.Result result = SERVER_FILE.load();
        if (result instanceof JsonConfigFile.Loaded loaded) {
            ConfigProblems.clear(spec.displayPath());
            now = loaded.values();
            if (reload) {
                List<String> later = now.changesFrom(before, true);
                if (!later.isEmpty()) {
                    Stormcaller.LOGGER.info("Stormcaller config {}: takes effect on the next server start: {}",
                            spec.displayPath(), String.join(", ", later));
                }
                now = now.keepRestartValues(before);
            }
        } else {
            String detail = ((JsonConfigFile.Broken) result).detail();
            ConfigProblems.report(spec.displayPath(), detail, reload);
            Stormcaller.LOGGER.error("Stormcaller config: {} is not valid JSON ({}). {}; the file was not changed.",
                    spec.displayPath(), detail, reload ? "Keeping the values in effect" : "Using the defaults");
            now = reload ? before : ConfigValues.defaults(spec);
            broke = true;
        }
        server = now;
        // a broken file was not read: the error above says that the values stay, "reloaded, no changes" would mislead
        if (reload && !broke) {
            List<String> changes = now.changesFrom(before, false);
            Stormcaller.LOGGER.info("Stormcaller config {}: reloaded, {}", spec.displayPath(),
                    changes.isEmpty() ? "no changes" : "changed: " + String.join(", ", changes));
        }
    }

    /** The values in effect on this server, for the clients. */
    public static ServerConfigPayload payload() {
        return new ServerConfigPayload(ConfigReader.toJson(server, false).toString());
    }

    // ---- client ----

    /** Client init: reads client.json. */
    public static void initClient() {
        loadClient(false);
    }

    /** Resources reloaded (F3+T, also once during startup). */
    public static void reloadClient() {
        loadClient(true);
    }

    private static void loadClient(boolean reload) {
        ConfigSpec spec = StormcallerClientConfig.SPEC;
        ConfigValues before = client;
        JsonConfigFile.Result result = CLIENT_FILE.load();
        if (result instanceof JsonConfigFile.Loaded loaded) {
            ConfigProblems.clear(spec.displayPath());
            client = loaded.values();
            if (reload) {
                List<String> changes = client.changesFrom(before, false);
                if (!changes.isEmpty()) {
                    Stormcaller.LOGGER.info("Stormcaller config {}: reloaded, changed: {}", spec.displayPath(), String.join(", ", changes));
                }
            }
        } else {
            String detail = ((JsonConfigFile.Broken) result).detail();
            ConfigProblems.report(spec.displayPath(), detail, reload);
            Stormcaller.LOGGER.error("Stormcaller config: {} is not valid JSON ({}). {}; the file was not changed.",
                    spec.displayPath(), detail, reload ? "Keeping the values in effect" : "Using the defaults");
            if (!reload) {
                client = ConfigValues.defaults(spec);
            }
        }
    }

    /** The values a remote server sent. Checked with the same rules as the file, nothing is written. */
    public static void applyRemote(String json) {
        ConfigReader.Result result;
        try {
            result = ConfigReader.read(StormcallerConfig.SPEC, JsonParser.parseString(json).getAsJsonObject(), false);
        } catch (RuntimeException e) {
            Stormcaller.LOGGER.error("Stormcaller config: the server sent config values that cannot be read ({})", JsonConfigFile.detail(e));
            return;
        }
        ConfigValues before = remote != null ? remote : server;
        remote = result.values();
        List<String> changes = remote.changesFrom(before, false);
        Stormcaller.LOGGER.info("Stormcaller config: got the server config ({} values{})", StormcallerConfig.SPEC.keys().size(),
                changes.isEmpty() ? "" : "; changed: " + String.join(", ", changes));
    }

    /** This client left the remote server: its own server.json counts again. */
    public static void clearRemote() {
        remote = null;
    }
}
