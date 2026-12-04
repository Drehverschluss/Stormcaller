package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import com.google.gson.Gson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.tiny_config.ConfigManager;
import net.tiny_config.versioning.Versionable;

/**
 * Guard around the tiny_config files of Stormcaller ({@code equipment.json}, {@code effects.json},
 * {@code summoned_entities.json}, {@code trinkets.json}, {@code tweaks.json}).
 * <p>
 * tiny_config catches every error while reading, keeps its defaults and then writes them over the file
 * ({@code sanitize}): one typo would silently remove everything a pack changed in the file. Here the file is checked
 * first, with the same Gson call tiny_config uses. A file that fails is left as it is for the whole session (every
 * later {@link #save} skips it), its defaults apply, the log has an error and operators get a chat line
 * ({@link ConfigProblems}). Valid files take exactly the way they took before ({@code refresh()}, {@code save()}).
 */
public final class SafeConfig {
    private static final Gson GSON = new Gson();
    private static final Set<ConfigManager<?>> BROKEN = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    private SafeConfig() {}

    /** Instead of {@code manager.refresh()}. */
    public static void refresh(ConfigManager<?> manager) {
        Path path = path(manager);
        String display = "config/" + (manager.directory == null || manager.directory.isEmpty() ? "" : manager.directory + "/")
                + manager.configName + ".json";
        if (Files.exists(path)) {
            String text;
            try {
                text = Files.readString(path, StandardCharsets.UTF_8);
            } catch (IOException e) {
                broken(manager, display, "cannot be read: " + e);
                return;
            }
            if (text.isBlank()) {
                // tiny_config would read null as the value; an empty file has nothing to keep, so it gets the defaults
                Stormcaller.LOGGER.info("Stormcaller config: {} is empty, writing the defaults", display);
                stampSchemaVersion(manager);
                manager.save();
                ConfigProblems.clear(display);
                return;
            }
            Object parsed;
            try {
                parsed = GSON.fromJson(text, manager.value.getClass());
            } catch (RuntimeException e) {
                broken(manager, display, JsonConfigFile.detail(e));
                return;
            }
            if (parsed == null) {
                broken(manager, display, "the file is not a JSON object ({ ... })");
                return;
            }
            if (parsed instanceof Versionable versionable && manager.requiredSchemaVersion > 0
                    && versionable.getSchemaVersion() < manager.requiredSchemaVersion) {
                Stormcaller.LOGGER.warn("Stormcaller config: {} has schema_version {} (needs {}), so its values are reset to"
                        + " the defaults (like Spell Engine and Wizards do)", display, versionable.getSchemaVersion(),
                        manager.requiredSchemaVersion);
                JsonConfigFile.backup(path);
            }
        } else {
            stampSchemaVersion(manager);
        }
        ConfigProblems.clear(display);
        manager.refresh();
    }

    /**
     * A new file gets the schema version the manager needs. tiny_config only sets it when it reads an existing file, so a
     * file it creates would say {@code schema_version 0} and count as outdated at the next start (warning and .bak).
     */
    private static void stampSchemaVersion(ConfigManager<?> manager) {
        if (manager.value instanceof Versionable versionable && manager.requiredSchemaVersion > 0) {
            versionable.setSchemaVersion(manager.requiredSchemaVersion);
        }
    }

    /** Instead of {@code manager.save()}: does nothing for a file that was not valid JSON. */
    public static void save(ConfigManager<?> manager) {
        if (!BROKEN.contains(manager)) {
            manager.save();
        }
    }

    private static void broken(ConfigManager<?> manager, String display, String detail) {
        BROKEN.add(manager);
        ConfigProblems.report(display, detail, false);
        Stormcaller.LOGGER.error("Stormcaller config: {} is not valid JSON ({}). Using the defaults; the file was not changed,"
                + " fix it and restart.", display, detail);
    }

    private static Path path(ConfigManager<?> manager) {
        Path dir = Services.PLATFORM.configDir();
        if (manager.directory != null && !manager.directory.isEmpty()) {
            dir = dir.resolve(manager.directory);
        }
        return dir.resolve(manager.configName + ".json");
    }
}
