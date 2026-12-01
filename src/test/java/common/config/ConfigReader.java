package common.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Pembaca konfigurasi terpusat.
 *
 * <p>Urutan prioritas pengambilan nilai:
 * <ol>
 *     <li>System property  (contoh: -Dweb.headless=false)</li>
 *     <li>Environment variable (contoh: WEB_HEADLESS=false)</li>
 *     <li>File {@code src/test/resources/config.properties}</li>
 * </ol>
 *
 * <p>Dengan urutan ini, nilai sensitif seperti {@code api.app.id} bisa
 * di-inject dari GitHub Secrets tanpa mengubah kode sama sekali.
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties tidak ditemukan di classpath");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca config.properties", e);
        }
    }

    private ConfigReader() {
        // utility class
    }

    public static String get(String key) {
        String fromSystem = System.getProperty(key);
        if (isNotBlank(fromSystem)) {
            return fromSystem.trim();
        }

        String fromEnv = System.getenv(toEnvName(key));
        if (isNotBlank(fromEnv)) {
            return fromEnv.trim();
        }

        String fromFile = PROPERTIES.getProperty(key);
        if (fromFile == null) {
            throw new IllegalArgumentException("Konfigurasi '" + key + "' tidak ditemukan");
        }
        return fromFile.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static long getLong(String key) {
        return Long.parseLong(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /** {@code web.headless} -> {@code WEB_HEADLESS} */
    private static String toEnvName(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
