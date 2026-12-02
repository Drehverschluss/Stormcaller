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
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Takes the values of the TOML config files of Stormcaller up to 0.4.1 ({@code config/stormcaller-server.toml},
 * {@code stormcaller-client.toml}) over into {@code config/stormcaller/server.json} and {@code client.json}, once.
 * <ul>
 *     <li>Only while the JSON file does not exist yet. Source: the file in {@code config/}, else the one in
 *     {@code defaultconfigs/} (where NeoForge took a missing file from).</li>
 *     <li>Same rules as for the JSON file ({@link ConfigReader}): ranges, choices, types; the key
 *     {@code ricochet.fix_all_spells} (up to 0.2.0) as before; missing keys get their default, unknown ones are
 *     ignored.</li>
 *     <li>The file in {@code config/} is renamed to {@code <name>.toml.migrated}, the one in {@code defaultconfigs/}
 *     belongs to the pack and stays.</li>
 *     <li>A file that cannot be read is not taken over and not renamed; the JSON file gets the defaults.</li>
 *     <li>{@code saves/<world>/serverconfig/stormcaller-server.toml} (a per-world override of NeoForge) is not taken
 *     over, because server.json counts for every world; a warning names it ({@link #warnWorldOverride}).</li>
 * </ul>
 * Fabric never had TOML files, so this part only exists here.
 */
public final class TomlMigration {
    public static final String SERVER_TOML = "stormcaller-server.toml";
    public static final String CLIENT_TOML = "stormcaller-client.toml";

    private TomlMigration() {}

    /** Mod constructor, before {@code Stormcaller.init()}. */
    public static void server() {
        migrate(StormcallerConfigs.serverFile(), SERVER_TOML);
    }

    /** Client mod constructor, before {@code StormcallerClient.init()}. */
    public static void client() {
        migrate(StormcallerConfigs.clientFile(), CLIENT_TOML);
    }

    /** Server start: the old per-world override is no longer read. */
    public static void warnWorldOverride(MinecraftServer server) {
        Path override = server.getWorldPath(new LevelResource("serverconfig")).resolve(SERVER_TOML);
        if (Files.exists(override)) {
            Stormcaller.LOGGER.warn("Stormcaller config: {} is no longer read (its values were not taken over); copy them into {}",
                    override.toAbsolutePath().normalize(), StormcallerConfig.SPEC.displayPath());
        }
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
        Config config;
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            config = new TomlParser().parse(reader);
        } catch (IOException | RuntimeException e) {
            Stormcaller.LOGGER.warn("Stormcaller config: cannot read {} ({}), nothing taken over; {} gets the defaults. Fix the"
                    + " TOML file and delete {} to take it over on the next start.", show(gameDir, source),
                    JsonConfigFile.detail(e), spec.displayPath(), spec.displayPath());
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
        String sourceName = show(gameDir, source);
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
            Path migrated = toml.resolveSibling(tomlName + ".migrated");
            try {
                Files.move(toml, migrated, StandardCopyOption.REPLACE_EXISTING);
                Stormcaller.LOGGER.info("Stormcaller config: renamed {} to {}", sourceName, migrated.getFileName());
            } catch (IOException e) {
                Stormcaller.LOGGER.warn("Stormcaller config: cannot rename {} ({}); it is no longer read", sourceName, e.toString());
            }
        } else {
            Stormcaller.LOGGER.info("Stormcaller config: {} is no longer used; ship {} instead", sourceName, spec.displayPath());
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
