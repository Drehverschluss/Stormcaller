package com.drehverschluss.stormcaller.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** All values of one config file at one moment. Never changed after it is built; a new load makes a new object. */
public final class ConfigValues {
    private final ConfigSpec spec;
    private final Map<ConfigKey<?>, Object> values;

    ConfigValues(ConfigSpec spec, Map<ConfigKey<?>, Object> values) {
        this.spec = spec;
        Map<ConfigKey<?>, Object> copy = new IdentityHashMap<>();
        for (ConfigKey<?> key : spec.keys()) {
            Object value = values.get(key);
            copy.put(key, value != null ? value : key.defaultValue());
        }
        this.values = Collections.unmodifiableMap(copy);
    }

    public static ConfigValues defaults(ConfigSpec spec) {
        return new ConfigValues(spec, Map.of());
    }

    public ConfigSpec spec() {
        return spec;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(ConfigKey<T> key) {
        T value = (T) values.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Stormcaller config: no entry for " + key + " in " + spec.fileName());
        }
        return value;
    }

    /** These values, but the keys of restart sections keep the values of {@code active}. */
    ConfigValues keepRestartValues(ConfigValues active) {
        Map<ConfigKey<?>, Object> merged = new IdentityHashMap<>(values);
        for (ConfigKey<?> key : spec.keys()) {
            if (spec.restart(key)) {
                merged.put(key, active.values.get(key));
            }
        }
        return new ConfigValues(spec, merged);
    }

    /** {@code section.name old -> new} for every key whose value differs, in file order. */
    public List<String> changesFrom(ConfigValues before, boolean restartOnly) {
        List<String> changes = new ArrayList<>();
        for (ConfigKey<?> key : spec.keys()) {
            if (restartOnly && !spec.restart(key)) {
                continue;
            }
            Object old = before.values.get(key);
            Object now = values.get(key);
            if (!Objects.equals(old, now)) {
                changes.add(key.dotted() + " " + show(key, old) + " -> " + show(key, now));
            }
        }
        return changes;
    }

    /** {@code section.name = value} for every key that is not at its default, in file order. */
    public List<String> notDefault() {
        List<String> result = new ArrayList<>();
        for (ConfigKey<?> key : spec.keys()) {
            Object value = values.get(key);
            if (!Objects.equals(value, key.defaultValue())) {
                result.add(key.dotted() + " = " + show(key, value));
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static <T> String show(ConfigKey<T> key, Object value) {
        return key.show((T) value);
    }
}
