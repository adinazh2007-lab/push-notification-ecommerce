package kz.nku.push.config;

import java.io.InputStream;
import java.util.Properties;

/** Reads settings from app.properties. Environment variables override the file. */
public class AppConfig {

    private final Properties props = new Properties();

    public AppConfig() {
        try (InputStream in = AppConfig.class.getResourceAsStream("/app.properties")) {
            if (in != null) props.load(in);
        } catch (Exception e) {
            System.out.println("Warning: app.properties not loaded, using defaults");
        }
    }

    public String get(String key, String defaultValue) {
        String envKey = key.toUpperCase().replace('.', '_');   // db.type -> DB_TYPE
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) return env;
        return props.getProperty(key, defaultValue);
    }
}
