package db;

import exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String SCHEMA_FILE = "schema.sql";

    private DatabaseInitializer() {}

    public static void init() {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            InputStream inputStream = DatabaseInitializer.class.getClassLoader().getResourceAsStream(SCHEMA_FILE);
            if (inputStream == null) {
                throw new DatabaseException("Schema file not found: " + SCHEMA_FILE, null);
            }

            String sqlScript;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                sqlScript = reader.lines().collect(Collectors.joining("\n"));
            }

            for (String query : sqlScript.split(";")) {
                if (!query.trim().isEmpty()) {
                    statement.execute(query);
                }
            }
            LOGGER.info("Database initialized successfully.");

        } catch (Exception exception) {
            throw new DatabaseException("Failed to initialize database", exception);
        }
    }
}