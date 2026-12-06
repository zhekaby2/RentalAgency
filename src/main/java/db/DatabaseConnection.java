package db;

import config.ApplicationConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // В SQLite эти настройки действуют только для одного соединения,
    // поэтому их нужно выполнять при каждом подключении.
    private static final String ENABLE_FOREIGN_KEYS_SQL = "PRAGMA foreign_keys = ON";
    private static final String BUSY_TIMEOUT_SQL = "PRAGMA busy_timeout = 5000";

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(ApplicationConfig.getDbUrl());
        try (Statement statement = connection.createStatement()) {
            statement.execute(ENABLE_FOREIGN_KEYS_SQL);
            statement.execute(BUSY_TIMEOUT_SQL);
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
        return connection;
    }
}
