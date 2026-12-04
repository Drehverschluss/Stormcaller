package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.fml.loading.FMLConfig;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

/**
 * Takes the values of the TOML config files of Stormcaller up to 0.4.1+1.20.1 over into
 * {@code config/stormcaller/server.json} and {@code client.json}.
 * <p>
 * Forge 1.20.1 kept the server config <b>per world</b> ({@code saves/<world>/serverconfig/stormcaller-server.toml},
 * on a server {@code world/serverconfig/}); a new world got a copy of {@code defaultconfigs/stormcaller-server.toml} if
 * there was one. {@code server.json} counts for every world. So:
 * <ul>
 *     <li><b>Mod start</b> ({@link #server}), only while server.json does not exist: the values of
 *     {@code config/stormcaller-server.toml} (rare on Forge), else of {@code defaultconfigs/stormcaller-server.toml}.
 *     The file in {@code config/} is renamed to {@code .toml.migrated}, the one in {@code defaultconfigs/} belongs to
 *     the pack and stays.</li>
 *     <li><b>Server start</b> ({@link #world}, before anything reads the values of this session): the per-world file was
 *     the one that really counted, so the first world opened with such a file overrides the values of server.json with
 *     its values (keys it has; the others keep their value from server.json). The world file is renamed to
 *     {@code .toml.migrated}. That a world file was taken over is kept in {@link #MARKER} next to server.json, so every
 *     later world with such a file only gets a warning listing the values that differ from server.json; its file
 *     stays. The marker goes away when server.json is created anew.</li>
 *     <li>A server.json that is not valid JSON: no takeover, the world file stays (the error of the broken file is in
 *     the log anyway).</li>
 *     <li><b>Client start</b> ({@link #client}): {@code config/stormcaller-client.toml} (else from
 *     {@code defaultconfigs/}) into client.json, while client.json does not exist.</li>
 * </ul>
 * Same rules as for the JSON file ({@link ConfigReader}): ranges, choices, types; the key {@code ricochet.fix_all_spells}
 * as an old name; unknown keys are ignored. NightConfig comes with Forge; nothing of it is shipped.
 */
public final class TomlMigration {
    public static final String SERVER_TOML = "stormcaller-server.toml";
    public static final String CLIENT_TOML = "stormcaller-client.toml";
    /** Next to server.json: a per-world file was taken over (world name, file and time inside, for people). */
    public static final String MARKER = "server_world_toml_taken_over.txt";

    private TomlMigration() {}

    /** Mod constructor, before {@code Stormcaller.init()}. */
    public static void server() {
        JsonConfigFile file = StormcallerConfigs.serverFile();
        if (!file.exists()) {
            // a new server.json starts a new takeover: the next world with a TOML file counts again
            deleteMarker(file);
        }
        migrate(file, SERVER_TOML);
    }

    /** Client part, before {@code StormcallerClient.init()}. */
    public static void client() {
        migrate(StormcallerConfigs.clientFile(), CLIENT_TOML);
    }

    /**
     * Server start (Forge {@code ServerAboutToStartEvent}, before the common part reads server.json again): the per-world
     * TOML file of this world, if it has one.
     */
    public static void world(MinecraftServer server) {
        Path toml = server.getWorldPath(new LevelResource("serverconfig")).resolve(SERVER_TOML);
        if (!Files.exists(toml)) {
            return;
        }
        JsonConfigFile file = StormcallerConfigs.serverFile();
        ConfigSpec spec = file.spec();
        Path gameDir = FMLPaths.GAMEDIR.get();
        String tomlName = show(gameDir, toml);
        String worldName = server.getWorldData().getLevelName();

        JsonConfigFile.Result current = file.peek();
        if (!(current instanceof JsonConfigFile.Loaded loaded)) {
            Stormcaller.LOGGER.error("Stormcaller config: {} is not valid JSON ({}), so {} of the world \"{}\" was not taken over and"
                    + " stays. Fix {} and start the world again.", spec.displayPath(), ((JsonConfigFile.Broken) current).detail(),
                    tomlName, worldName, spec.displayPath());
            return;
        }
        Config config = parse(toml, spec, tomlName);
        if (config == null) {
            return;
        }
        Path marker = marker(file);
        boolean takenOver = Files.exists(marker);

        // the values of server.json, overwritten by every key the world file has
        JsonObject raw = ConfigReader.toJson(loaded.values(), false);
        for (ConfigSpec.Section section : spec.sections()) {
            JsonObject object = raw.getAsJsonObject(section.name());
            for (ConfigKey<?> key : spec.keysOf(section.name())) {
                Object value = config.get(key.path());
                if (value != null) {
                    object.add(key.name(), json(value));
                }
            }
            for (Map.Entry<String, ConfigKey<?>> rename : spec.renamed().entrySet()) {
                String[] path = rename.getKey().split("\\.", 2);
                ConfigKey<?> key = rename.getValue();
                Object old = path[0].equals(section.name()) ? config.get(List.of(path[0], path[1])) : null;
                if (old != null && config.get(key.path()) == null) {
                    // an old file with only the old name (the new name wins if both are there)
                    object.add(key.name(), json(old));
                    if (!takenOver) {
                        Stormcaller.LOGGER.info("Stormcaller config {}: [{}] {} is now called {}, took over the old value {}",
                                tomlName, path[0], path[1], key.name(), old);
                    }
                }
            }
        }
        ConfigReader.Result result = ConfigReader.read(spec, raw, false);
        List<String> differ = result.values().changesFrom(loaded.values(), false);

        if (takenOver) {
            Stormcaller.LOGGER.warn("Stormcaller config: {} of the world \"{}\" is not read; the values in {} count for every world"
                    + " (a per-world file was taken over before, see {}). {}", tomlName, worldName, spec.displayPath(),
                    show(gameDir, marker), differ.isEmpty() ? "It has the same values."
                            : "Values that differ (server.json -> this file): " + String.join(", ", differ));
            return;
        }

        result.infos().forEach(line -> Stormcaller.LOGGER.info("Stormcaller config {}: {}", tomlName, line));
        result.warnings().forEach(line -> Stormcaller.LOGGER.warn("Stormcaller config {}: {}", tomlName, line));
        try {
            file.write(result.values());
        } catch (IOException e) {
            Stormcaller.LOGGER.error("Stormcaller config: cannot write {}, {} not taken over", spec.displayPath(), tomlName, e);
            return;
        }
        Stormcaller.LOGGER.info("Stormcaller config: took over {} of the world \"{}\" into {} ({}); they count for every world from now on",
                tomlName, worldName, spec.displayPath(), differ.isEmpty() ? "same values as before"
                        : "changed: " + String.join(", ", differ));
        writeMarker(marker, worldName, tomlName);
        rename(toml, tomlName);
    }

    private static void migrate(JsonConfigFile file, String tomlName) {
        ConfigSpec spec = file.spec();
        Path gameDir = FMLPaths.GAMEDIR.get();
        Path toml = FMLPaths.CONFIGDIR.get().resolve(tomlName);
        if (file.exists()) {
            if (Files.exists(toml)) {
                Stormcaller.LOGGER.warn("Stormcaller config: {} is no longer read, the values in {} count", show(gameDir, toml), spec.displayPath());
            }
            return;
        }
        Path defaults = gameDir.resolve(FMLConfig.defaultConfigPath()).resolve(tomlName);
        Path source = Files.exists(toml) ? toml : Files.exists(defaults) ? defaults : null;
        if (source == null) {
            return;
        }
        String sourceName = show(gameDir, source);
        Config config = parse(source, spec, sourceName);
        if (config == null) {
            return;
        }

        JsonObject raw = new JsonObject();
        int found = 0;
        for (ConfigSpec.Section section : spec.sections()) {
            JsonObject object = new JsonObject();
            for (ConfigKey<?> key : spec.keysOf(section.name())) {
                Object value = config.get(key.path());
                if (value != null) {
                    object.add(key.name(), json(value));
                    found++;
                }
            }
            for (Map.Entry<String, ConfigKey<?>> rename : spec.renamed().entrySet()) {
                String[] path = rename.getKey().split("\\.", 2);
                Object value = path[0].equals(section.name()) ? config.get(List.of(path[0], path[1])) : null;
                if (value != null) {
                    object.add(path[1], json(value));
                    found++;
                }
            }
            raw.add(section.name(), object);
        }
        ConfigReader.Result result = ConfigReader.read(spec, raw, false);
        result.infos().forEach(line -> Stormcaller.LOGGER.info("Stormcaller config {}: {}", sourceName, line));
        result.warnings().forEach(line -> Stormcaller.LOGGER.warn("Stormcaller config {}: {}", sourceName, line));
        try {
            file.write(result.values());
        } catch (IOException e) {
            Stormcaller.LOGGER.error("Stormcaller config: cannot write {}, nothing taken over", spec.displayPath(), e);
            return;
        }
        List<String> changed = result.values().notDefault();
        Stormcaller.LOGGER.info("Stormcaller config: took over {} values from {} into {} ({})", found, sourceName,
                spec.displayPath(), changed.isEmpty() ? "all at their default" : changed.size() + " differ from the default: "
                        + String.join(", ", changed));
        if (source.equals(toml)) {
            rename(toml, sourceName);
        } else {
            Stormcaller.LOGGER.info("Stormcaller config: {} is no longer used; ship {} instead", sourceName, spec.displayPath());
        }
    }

    /** The TOML file, or null (warning) if it cannot be read. */
    @Nullable
    private static Config parse(Path source, ConfigSpec spec, String sourceName) {
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            return new TomlParser().parse(reader);
        } catch (IOException | RuntimeException e) {
            Stormcaller.LOGGER.warn("Stormcaller config: cannot read {} ({}), nothing taken over; {} stays as it is. Fix the"
                    + " TOML file to take it over (for config/ and defaultconfigs/: delete {} too).", sourceName,
                    JsonConfigFile.detail(e), spec.displayPath(), spec.displayPath());
            return null;
        }
    }

    private static void rename(Path toml, String tomlName) {
        Path migrated = toml.resolveSibling(toml.getFileName() + ".migrated");
        try {
            Files.move(toml, migrated, StandardCopyOption.REPLACE_EXISTING);
            Stormcaller.LOGGER.info("Stormcaller config: renamed {} to {}", tomlName, migrated.getFileName());
        } catch (IOException e) {
            Stormcaller.LOGGER.warn("Stormcaller config: cannot rename {} ({}); it is no longer read", tomlName, e.toString());
        }
    }

    private static Path marker(JsonConfigFile file) {
        return file.path().resolveSibling(MARKER);
    }

    private static void writeMarker(Path marker, String worldName, String tomlName) {
        String text = String.join("\n",
                "Stormcaller took the values of a per-world config file over into server.json (Forge 1.20.1, once).",
                "Per-world files of other worlds are no longer taken over; the log lists their values on every start.",
                "Delete this file to take over the file of the next world that has one (it then overrides server.json again).",
                "world: " + worldName,
                "file: " + tomlName,
                "time: " + LocalDateTime.now().withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                "");
        try {
            Files.writeString(marker, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Stormcaller.LOGGER.warn("Stormcaller config: cannot write {} ({}); the next world with a TOML file would be taken over too",
                    marker, e.toString());
        }
    }

    private static void deleteMarker(JsonConfigFile file) {
        try {
            if (Files.deleteIfExists(marker(file))) {
                Stormcaller.LOGGER.info("Stormcaller config: {} is created anew, removed {}", file.spec().displayPath(), MARKER);
            }
        } catch (IOException e) {
            Stormcaller.LOGGER.warn("Stormcaller config: cannot delete {} ({})", marker(file), e.toString());
        }
    }

    private static JsonElement json(Object value) {
        if (value instanceof Boolean b) {
            return new JsonPrimitive(b);
        }
        if (value instanceof Number n) {
            return new JsonPrimitive(n);
        }
        if (value instanceof Enum<?> e) {
            return new JsonPrimitive(e.name());
        }
        return new JsonPrimitive(String.valueOf(value));
    }

    private static String show(Path gameDir, Path path) {
        Path absolute = path.toAbsolutePath().normalize();
        Path base = gameDir.toAbsolutePath().normalize();
        return (absolute.startsWith(base) ? base.relativize(absolute) : absolute).toString().replace('\\', '/');
    }
}
