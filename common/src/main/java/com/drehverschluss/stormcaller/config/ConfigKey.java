package com.drehverschluss.stormcaller.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * One value of the Stormcaller config: which file ({@link Type}), where in it ({@code section.name}), its default, its
 * comment and what is allowed (range or choices). Common code reads values only through these keys
 * ({@link StormcallerConfig#get}); {@link ConfigReader} uses the rest to check and write the JSON files.
 *
 * @param <T> type of the value
 */
public abstract class ConfigKey<T> {
    /** SERVER: config of the world/server, synced to the clients. CLIENT: what this client draws. */
    public enum Type { SERVER, CLIENT }

    private final Type type;
    private final String section;
    private final String name;
    private final T defaultValue;
    private final List<String> comment;

    private ConfigKey(Type type, String section, String name, T defaultValue, String... comment) {
        this.type = type;
        this.section = section;
        this.name = name;
        this.defaultValue = defaultValue;
        this.comment = List.of(comment);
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

    /** Comment lines of this key, as in the old TOML file (without default and range). */
    public List<String> comment() {
        return comment;
    }

    /** {@code [section, name]}. */
    public List<String> path() {
        return List.of(section, name);
    }

    /** {@code section.name}, for log lines. */
    public String dotted() {
        return section + "." + name;
    }

    /** "Default 0.5, range 0.0 to 60.0." and the like, the last sentence of the comment in the file. */
    public abstract String defaultAndRange();

    /** The value as JSON. */
    public abstract JsonElement toJson(T value);

    /**
     * Reads a value of the file.
     *
     * @return the value to use and, if it had to be changed, why (null when the value was fine)
     */
    public abstract Checked<T> read(JsonElement element);

    /** The value as text, for log lines. */
    public String show(T value) {
        return String.valueOf(value);
    }

    @Override
    public String toString() {
        return type + ":" + dotted();
    }

    /**
     * Result of {@link #read}.
     *
     * @param value   the value to use
     * @param message why it differs from the file, null if the value in the file was used as it is
     * @param warning true: a value of the user was lost or changed (warning and backup); false: only the spelling
     */
    public record Checked<T>(T value, String message, boolean warning) {
        static <T> Checked<T> ok(T value) {
            return new Checked<>(value, null, false);
        }

        static <T> Checked<T> warn(T value, String message) {
            return new Checked<>(value, message, true);
        }

        static <T> Checked<T> spelling(T value, String message) {
            return new Checked<>(value, message, false);
        }
    }

    Checked<T> wrongType(JsonElement element, String expected) {
        return Checked.warn(defaultValue, dotted() + " = " + element + " is not " + expected + ", using the default " + show(defaultValue));
    }

    private static JsonPrimitive primitive(JsonElement element) {
        return element != null && element.isJsonPrimitive() ? element.getAsJsonPrimitive() : null;
    }

    public static final class Bool extends ConfigKey<Boolean> {
        public Bool(Type type, String section, String name, boolean defaultValue, String... comment) {
            super(type, section, name, defaultValue, comment);
        }

        @Override
        public String defaultAndRange() {
            return "Default " + defaultValue() + ".";
        }

        @Override
        public JsonElement toJson(Boolean value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Checked<Boolean> read(JsonElement element) {
            JsonPrimitive p = primitive(element);
            return p != null && p.isBoolean() ? Checked.ok(p.getAsBoolean()) : wrongType(element, "true or false");
        }
    }

    public static final class Int extends ConfigKey<Integer> {
        private final int min;
        private final int max;

        public Int(Type type, String section, String name, int defaultValue, int min, int max, String... comment) {
            super(type, section, name, defaultValue, comment);
            this.min = min;
            this.max = max;
        }

        public int min() {
            return min;
        }

        public int max() {
            return max;
        }

        @Override
        public String defaultAndRange() {
            return "Default " + defaultValue() + ", range " + min + " to " + max + ".";
        }

        @Override
        public JsonElement toJson(Integer value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Checked<Integer> read(JsonElement element) {
            JsonPrimitive p = primitive(element);
            if (p == null || !p.isNumber()) {
                return wrongType(element, "a whole number");
            }
            BigDecimal number;
            try {
                number = p.getAsBigDecimal();
            } catch (NumberFormatException e) {
                // NaN, Infinity (lenient JSON)
                return wrongType(element, "a whole number");
            }
            if (number.stripTrailingZeros().scale() > 0) {
                return wrongType(element, "a whole number");
            }
            if (number.compareTo(BigDecimal.valueOf(min)) < 0 || number.compareTo(BigDecimal.valueOf(max)) > 0) {
                int clamped = number.compareTo(BigDecimal.valueOf(min)) < 0 ? min : max;
                return Checked.warn(clamped, dotted() + " = " + number.toPlainString() + " is out of range " + min + " to " + max + ", using " + clamped);
            }
            return Checked.ok(number.intValueExact());
        }
    }

    public static final class Num extends ConfigKey<Double> {
        private final double min;
        private final double max;

        public Num(Type type, String section, String name, double defaultValue, double min, double max, String... comment) {
            super(type, section, name, defaultValue, comment);
            this.min = min;
            this.max = max;
        }

        public double min() {
            return min;
        }

        public double max() {
            return max;
        }

        @Override
        public String defaultAndRange() {
            return "Default " + defaultValue() + ", range " + min + " to " + max + ".";
        }

        @Override
        public JsonElement toJson(Double value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Checked<Double> read(JsonElement element) {
            JsonPrimitive p = primitive(element);
            if (p == null || !p.isNumber()) {
                return wrongType(element, "a number");
            }
            double value;
            try {
                value = p.getAsDouble();
            } catch (NumberFormatException e) {
                return wrongType(element, "a number");
            }
            if (Double.isNaN(value)) {
                return wrongType(element, "a number");
            }
            if (value < min || value > max) {
                double clamped = value < min ? min : max;
                return Checked.warn(clamped, dotted() + " = " + value + " is out of range " + min + " to " + max + ", using " + clamped);
            }
            return Checked.ok(value);
        }
    }

    /** A text out of a fixed list (written as in the list, read ignoring case). */
    public static final class Str extends ConfigKey<String> {
        private final List<String> allowed;

        public Str(Type type, String section, String name, String defaultValue, List<String> allowed, String... comment) {
            super(type, section, name, defaultValue, comment);
            this.allowed = List.copyOf(allowed);
            if (!this.allowed.contains(defaultValue)) {
                throw new IllegalArgumentException("Stormcaller config: default of " + dotted() + " is not allowed");
            }
        }

        public List<String> allowed() {
            return allowed;
        }

        @Override
        public String defaultAndRange() {
            return "Default " + defaultValue() + ", allowed: " + String.join(", ", allowed) + ".";
        }

        @Override
        public JsonElement toJson(String value) {
            return new JsonPrimitive(value);
        }

        @Override
        public Checked<String> read(JsonElement element) {
            JsonPrimitive p = primitive(element);
            if (p == null || !p.isString()) {
                return wrongType(element, "one of " + String.join(", ", allowed));
            }
            String text = p.getAsString();
            for (String option : allowed) {
                if (option.equalsIgnoreCase(text)) {
                    return option.equals(text) ? Checked.ok(option)
                            : Checked.spelling(option, dotted() + " = \"" + text + "\" is written as \"" + option + "\"");
                }
            }
            return Checked.warn(defaultValue(), dotted() + " = \"" + text + "\" is not one of " + String.join(", ", allowed)
                    + ", using " + defaultValue());
        }
    }

    /** An enum value, written with the name of the constant (read ignoring case). */
    public static final class Choice<E extends Enum<E>> extends ConfigKey<E> {
        private final List<E> allowed;

        public Choice(Type type, String section, String name, E defaultValue, String... comment) {
            super(type, section, name, defaultValue, comment);
            this.allowed = Arrays.asList(defaultValue.getDeclaringClass().getEnumConstants());
        }

        private String names() {
            return String.join(", ", allowed.stream().map(Enum::name).toList());
        }

        @Override
        public String defaultAndRange() {
            return "Default " + defaultValue().name() + ", allowed: " + names() + ".";
        }

        @Override
        public JsonElement toJson(E value) {
            return new JsonPrimitive(value.name());
        }

        @Override
        public Checked<E> read(JsonElement element) {
            JsonPrimitive p = primitive(element);
            if (p == null || !p.isString()) {
                return wrongType(element, "one of " + names());
            }
            String text = p.getAsString();
            for (E option : allowed) {
                if (option.name().equalsIgnoreCase(text)) {
                    return option.name().equals(text) ? Checked.ok(option)
                            : Checked.spelling(option, dotted() + " = \"" + text + "\" is written as \"" + option.name() + "\"");
                }
            }
            return Checked.warn(defaultValue(), dotted() + " = \"" + text + "\" is not one of " + names() + ", using "
                    + defaultValue().name());
        }

        @Override
        public String show(E value) {
            return value.name().toUpperCase(Locale.ROOT);
        }
    }
}
