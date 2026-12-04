package com.drehverschluss.stormcaller.config;

import java.util.List;

/**
 * One value of the Stormcaller config: which file ({@link Type}), where in it ({@code [section] name}) and its default.
 * Common code reads values only through these keys ({@link StormcallerConfig#get}); the loader module defines the
 * actual file (comments, ranges, allowed values) for every key and answers {@link
 * com.drehverschluss.stormcaller.platform.services.IConfigHelper#get}.
 *
 * @param <T> type of the value
 */
public abstract class ConfigKey<T> {
    /** SERVER: config of the world/server, synced to the clients by Forge. CLIENT: what this client draws. */
    public enum Type { SERVER, CLIENT }

    private final Type type;
    private final String section;
    private final String name;
    private final T defaultValue;

    private ConfigKey(Type type, String section, String name, T defaultValue) {
        this.type = type;
        this.section = section;
        this.name = name;
        this.defaultValue = defaultValue;
    }

    public Type type() {
        return type;
    }

    public String section() {
        return section;
    }

    public String name() {
        return name;
    }

    public T defaultValue() {
        return defaultValue;
    }

    /** {@code [section, name]}. */
    public List<String> path() {
        return List.of(section, name);
    }

    @Override
    public String toString() {
        return type + ":" + section + "." + name;
    }

    public static final class Bool extends ConfigKey<Boolean> {
        public Bool(Type type, String section, String name, boolean defaultValue) {
            super(type, section, name, defaultValue);
        }
    }

    public static final class Int extends ConfigKey<Integer> {
        public Int(Type type, String section, String name, int defaultValue) {
            super(type, section, name, defaultValue);
        }
    }

    public static final class Num extends ConfigKey<Double> {
        public Num(Type type, String section, String name, double defaultValue) {
            super(type, section, name, defaultValue);
        }
    }

    public static final class Str extends ConfigKey<String> {
        public Str(Type type, String section, String name, String defaultValue) {
            super(type, section, name, defaultValue);
        }
    }

    public static final class Choice<E extends Enum<E>> extends ConfigKey<E> {
        public Choice(Type type, String section, String name, E defaultValue) {
            super(type, section, name, defaultValue);
        }
    }
}
