package pl.visualiti;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Pozycja i rozmiar panelu, zapisywane w config/visualiti.properties. */
public final class PanelConfig {
    private static final Logger LOG = LoggerFactory.getLogger("visualiti");

    public static final int MIN_W = 70;
    public static final int MIN_H = 30;

    public static int x = 8;
    public static int y = 8;
    public static int w = 170;
    public static int h = 52;

    private PanelConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visualiti.properties");
    }

    public static void load() {
        try {
            Path p = file();
            if (!Files.exists(p)) return;
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(p)) {
                props.load(in);
            }
            x = Math.max(0, readInt(props, "x", x));
            y = Math.max(0, readInt(props, "y", y));
            w = Math.max(MIN_W, Math.min(readInt(props, "w", w), 2000));
            h = Math.max(MIN_H, Math.min(readInt(props, "h", h), 1200));
        } catch (Exception e) {
            LOG.warn("Nie udalo sie wczytac konfiguracji panelu", e);
        }
    }

    public static void save() {
        try {
            Properties props = new Properties();
            props.setProperty("x", Integer.toString(x));
            props.setProperty("y", Integer.toString(y));
            props.setProperty("w", Integer.toString(w));
            props.setProperty("h", Integer.toString(h));
            try (OutputStream out = Files.newOutputStream(file())) {
                props.store(out, "Visualiti - pozycja i rozmiar panelu");
            }
        } catch (Exception e) {
            LOG.warn("Nie udalo sie zapisac konfiguracji panelu", e);
        }
    }

    private static int readInt(Properties props, String key, int fallback) {
        try {
            return Integer.parseInt(props.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
