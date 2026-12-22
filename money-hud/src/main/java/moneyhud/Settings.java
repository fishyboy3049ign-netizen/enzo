package moneyhud;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class Settings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("moneyhud.properties");
    private static final Properties VALUES = new Properties();

    static {
        if (Files.exists(FILE)) {
            try (Reader in = Files.newBufferedReader(FILE)) {
                VALUES.load(in);
            } catch (IOException ignored) {
            }
        }
    }

    private Settings() {}

    public static boolean on(String name) {
        return Boolean.parseBoolean(VALUES.getProperty(name, "true"));
    }

    public static int number(String name) {
        return Integer.parseInt(VALUES.getProperty(name, "0"));
    }

    public static void set(String name, Object value) {
        VALUES.setProperty(name, String.valueOf(value));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            VALUES.store(out, "Money HUD");
        } catch (IOException ignored) {
        }
    }
}
