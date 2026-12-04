package com.drehverschluss.stormcaller.config;

import com.drehverschluss.stormcaller.Stormcaller;
import com.drehverschluss.stormcaller.platform.Services;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;

/**
 * One of the two config files of Stormcaller ({@code config/stormcaller/server.json}, {@code client.json}): reads it,
 * checks it with {@link ConfigReader} and writes it back in its fixed form.
 * <p>
 * Reading and writing use Gson directly, not tiny_config like the other files of Stormcaller: tiny_config writes with
 * HTML escaping on, which turns {@code '} and {@code =} in the comments into {@code '} and {@code =}. The
 * file is read the same lenient way tiny_config reads ({@code new Gson().fromJson}).
 * <p>
 * A file that is not valid JSON is never written; the caller decides which values apply then.
 */
public final class JsonConfigFile {
    /** Same reader as tiny_config: lenient, so comments in the file are accepted (and lost on the next write). */
    private static final Gson READER = new Gson();
    private static final Gson WRITER = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final ConfigSpec spec;
    private FileTime loadedTime;

    public JsonConfigFile(ConfigSpec spec) {
        this.spec = spec;
    }

    public ConfigSpec spec() {
        return spec;
    }

    public Path path() {
        return Services.PLATFORM.configDir().resolve(Stormcaller.MODID).resolve(spec.fileName() + ".json");
    }

    public boolean exists() {
        return Files.exists(path());
    }

    /** Result of {@link #load}: the values, or why the file could not be read (then it was left as it is). */
    public sealed interface Result permits Loaded, Broken {}

    public record Loaded(ConfigValues values) implements Result {}

    /** @param detail what is wrong, e.g. "Unterminated object at line 12 column 5 path $.shock" */
    public record Broken(String detail) implements Result {}

    /** Reads, checks and writes the file (only if its content changes). Logs every correction. */
    public synchronized Result load() {
        Path path = path();
        JsonObject raw = null;
        String text = null;
        if (Files.exists(path)) {
            try {
                text = Files.readString(path, StandardCharsets.UTF_8);
            } catch (IOException e) {
                return broken("cannot be read: " + e);
            }
            if (!text.isBlank()) {
                try {
                    JsonElement element = READER.fromJson(text, JsonElement.class);
                    if (element == null || !element.isJsonObject()) {
                        return broken("the file is not a JSON object ({ ... })");
                    }
                    raw = element.getAsJsonObject();
                } catch (RuntimeException e) {
                    return broken(detail(e));
                }
            }
        }
        boolean fresh = raw == null;
        ConfigReader.Result result = ConfigReader.read(spec, fresh ? new JsonObject() : raw, fresh);
        result.infos().forEach(line -> Stormcaller.LOGGER.info("Stormcaller config {}: {}", spec.displayPath(), line));
        result.warnings().forEach(line -> Stormcaller.LOGGER.warn("Stormcaller config {}: {}", spec.displayPath(), line));
        if (!result.warnings().isEmpty() && text != null) {
            backup(path);
        }
        String written = WRITER.toJson(result.json());
        if (!written.equals(text)) {
            try {
                write(path, written);
                if (fresh) {
                    Stormcaller.LOGGER.info("Stormcaller config: created {} with the defaults", spec.displayPath());
                }
            } catch (IOException e) {
                Stormcaller.LOGGER.error("Stormcaller config: cannot write {}", path, e);
            }
        }
        loadedTime = modified(path);
        return new Loaded(result.values());
    }

    /** True if the file was changed (or deleted, or created, or written by {@link #write}) since the last {@link #load}. */
    public synchronized boolean changedSinceLoad() {
        FileTime now = modified(path());
        return now == null || !now.equals(loadedTime);
    }

    /**
     * Reads and checks the file like {@link #load}, but writes nothing and logs nothing (the TOML takeover of the Forge
     * part compares a per-world file with it). A missing or empty file gives the defaults.
     */
    public synchronized Result peek() {
        Path path = path();
        JsonObject raw = new JsonObject();
        if (Files.exists(path)) {
            try {
                String text = Files.readString(path, StandardCharsets.UTF_8);
                if (!text.isBlank()) {
                    JsonElement element = READER.fromJson(text, JsonElement.class);
                    if (element == null || !element.isJsonObject()) {
                        return new Broken("the file is not a JSON object ({ ... })");
                    }
                    raw = element.getAsJsonObject();
                }
            } catch (IOException e) {
                return new Broken("cannot be read: " + e);
            } catch (RuntimeException e) {
                return new Broken(detail(e));
            }
        }
        return new Loaded(ConfigReader.read(spec, raw, false).values());
    }

    /**
     * Writes values from outside (the TOML takeover of the Forge part), in the fixed form. The next
     * {@link #changedSinceLoad} is true, so the values are read again at the next server start.
     */
    public synchronized void write(ConfigValues values) throws IOException {
        write(path(), WRITER.toJson(ConfigReader.toJson(values, true)));
        loadedTime = null;
    }

    private Broken broken(String detail) {
        loadedTime = modified(path());
        return new Broken(detail);
    }

    /** First line of the innermost message ("Unterminated object at line 3 column 5 path $.shock"). */
    static String detail(Throwable error) {
        String message = null;
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t.getMessage() != null) {
                message = t.getMessage();
            }
        }
        if (message == null) {
            return error.getClass().getSimpleName();
        }
        int newline = message.indexOf('\n');
        return (newline >= 0 ? message.substring(0, newline) : message).trim();
    }

    private static void write(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(temp, content, StandardCharsets.UTF_8);
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Copies the file to {@code <name>.bak} (replacing an older backup). */
    static void backup(Path path) {
        Path backup = path.resolveSibling(path.getFileName() + ".bak");
        try {
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
            Stormcaller.LOGGER.warn("Stormcaller config: kept the file as it was in {}", backup.getFileName());
        } catch (IOException e) {
            Stormcaller.LOGGER.error("Stormcaller config: cannot back up {}", path, e);
        }
    }

    private static FileTime modified(Path path) {
        try {
            return Files.exists(path) ? Files.getLastModifiedTime(path) : null;
        } catch (IOException e) {
            return null;
        }
    }
}
