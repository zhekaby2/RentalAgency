package config;

import java.io.InputStream;
import java.util.Properties;
import exception.DatabaseException;

public class ApplicationConfig {
    private static final String APPLICATION_PROPERTIES = "config.properties";
    private static final String DB_URL_KEY = "db.url";
    private static final String SERVER_PORT_KEY = "server.port";

    private static final Properties properties = new Properties();

    static {
        try (InputStream inputStream = ApplicationConfig.class.getClassLoader().getResourceAsStream(APPLICATION_PROPERTIES)) {
            if (inputStream == null) {
                throw new DatabaseException("Configuration file not found: " + APPLICATION_PROPERTIES + " (copy config.properties.example to config.properties)", null);
            }
            properties.load(inputStream);
        } catch (Exception exception) {
            throw new DatabaseException("Failed to load configuration", exception);
        }
    }

    private ApplicationConfig() {}

    public static String getDbUrl() {
        return properties.getProperty(DB_URL_KEY);
    }

    public static int getServerPort() {
        return Integer.parseInt(properties.getProperty(SERVER_PORT_KEY));
    }
}
