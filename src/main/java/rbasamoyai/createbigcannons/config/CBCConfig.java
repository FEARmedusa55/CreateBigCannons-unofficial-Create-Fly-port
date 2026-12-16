package rbasamoyai.createbigcannons.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;
import rbasamoyai.createbigcannons.CreateBigCannons;

/**
 * Reads {@code config/createbigcannons.properties} over the values in {@link CBCDefaults}, and writes the file
 * with any setting it lacks. Read once, at start; a server's values are the ones that count for what happens.
 */
public final class CBCConfig {
    private static final String HEADER = """
            Create Big Cannons. Change a value and restart. Delete a line to get its default back.
            The server's file decides what happens in the world.""";

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(CreateBigCannons.MOD_ID + ".properties");
        Properties values = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                values.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                CreateBigCannons.LOGGER.error("Could not read {}; using the defaults", file, e);
                return;
            }
        }
        boolean missing = false;
        for (Field field : CBCDefaults.class.getDeclaredFields()) {
            int modifiers = field.getModifiers();
            if (!Modifier.isPublic(modifiers) || !Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) continue;
            String key = field.getName().toLowerCase(Locale.ROOT);
            try {
                String text = values.getProperty(key);
                if (text == null) {
                    values.setProperty(key, String.valueOf(field.get(null)));
                    missing = true;
                } else if (!set(field, text.strip())) {
                    CreateBigCannons.LOGGER.warn("{} in {} is not a usable value: {}", key, file.getFileName(), text);
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        if (!missing) return;
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            values.store(writer, HEADER);
        } catch (IOException e) {
            CreateBigCannons.LOGGER.error("Could not write {}", file, e);
        }
    }

    /** Numbers must be zero or more; lengths and times stay whole. */
    private static boolean set(Field field, String text) throws IllegalAccessException {
        Class<?> type = field.getType();
        try {
            if (type == boolean.class) {
                if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) return false;
                field.setBoolean(null, Boolean.parseBoolean(text));
            } else if (type == int.class) {
                int number = Integer.parseInt(text);
                if (number < 0) return false;
                field.setInt(null, number);
            } else if (type == float.class || type == double.class) {
                double number = Double.parseDouble(text);
                if (!(number >= 0) || Double.isInfinite(number)) return false;
                if (type == float.class) field.setFloat(null, (float) number);
                else field.setDouble(null, number);
            } else {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private CBCConfig() {
    }
}
