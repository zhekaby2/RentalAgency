package config;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) throw new RuntimeException("config.properties не найден");
            props.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения настроек", e);
        }
    }

    public static String getDbUrl() {
        return props.getProperty("db.url");
    }

    public static int getServerPort() {
        return Integer.parseInt(props.getProperty("server.port"));
    }
}