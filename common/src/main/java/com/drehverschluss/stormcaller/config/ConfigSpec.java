package com.drehverschluss.stormcaller.config;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One config file ({@code config/stormcaller/<fileName>.json}): its comment, its sections in file order and the keys
 * of every section in file order.
 *
 * @param fileName    file name without {@code .json}
 * @param type        SERVER or CLIENT
 * @param fileComment lines of the {@code _comment} at the top of the file
 * @param sections    sections in file order
 * @param keys        all keys; their order in this list is the order inside a section
 * @param renamed     old key paths ({@code section.old}) to the key that replaced them
 */
public record ConfigSpec(String fileName, ConfigKey.Type type, List<String> fileComment, List<Section> sections,
                         List<ConfigKey<?>> keys, Map<String, ConfigKey<?>> renamed) {
    /** Name of the comment entries, at the top of the file and in every section. */
    public static final String COMMENT = "_comment";

    /**
     * One section of the file.
     *
     * @param name    section name (JSON object at the top level)
     * @param restart true: changes only take effect on the next server start, not on {@code /reload}
     * @param comment comment lines of the section itself; the lines of its keys follow in the file
     */
    public record Section(String name, boolean restart, List<String> comment) {
        public Section(String name, boolean restart, String... comment) {
            this(name, restart, List.of(comment));
        }
    }

    public ConfigSpec {
        fileComment = List.copyOf(fileComment);
        sections = List.copyOf(sections);
        keys = List.copyOf(keys);
        renamed = new LinkedHashMap<>(renamed);
        Set<String> sectionNames = new HashSet<>();
        for (Section section : sections) {
            if (!sectionNames.add(section.name())) {
                throw new IllegalStateException("Stormcaller config " + fileName + ": section " + section.name() + " twice");
            }
        }
        Set<String> paths = new HashSet<>();
        for (ConfigKey<?> key : keys) {
            if (key.type() != type) {
                throw new IllegalStateException("Stormcaller config " + fileName + ": key " + key + " has the wrong type");
            }
            if (!sectionNames.contains(key.section())) {
                throw new IllegalStateException("Stormcaller config " + fileName + ": key " + key + " has no section");
            }
            if (key.name().equals(COMMENT) || !paths.add(key.dotted())) {
                throw new IllegalStateException("Stormcaller config " + fileName + ": key " + key + " defined twice");
            }
        }
        for (Map.Entry<String, ConfigKey<?>> entry : renamed.entrySet()) {
            if (paths.contains(entry.getKey()) || !keys.contains(entry.getValue())) {
                throw new IllegalStateException("Stormcaller config " + fileName + ": bad rename " + entry.getKey());
            }
        }
        renamed = Map.copyOf(renamed);
    }

    /** The keys of one section, in file order. */
    public List<ConfigKey<?>> keysOf(String section) {
        List<ConfigKey<?>> result = new ArrayList<>();
        for (ConfigKey<?> key : keys) {
            if (key.section().equals(section)) {
                result.add(key);
            }
        }
        return result;
    }

    public boolean restart(ConfigKey<?> key) {
        for (Section section : sections) {
            if (section.name().equals(key.section())) {
                return section.restart();
            }
        }
        return false;
    }

    /** {@code config/stormcaller/<fileName>.json}, for messages. */
    public String displayPath() {
        return "config/stormcaller/" + fileName + ".json";
    }
}
