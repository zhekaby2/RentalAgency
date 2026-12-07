package db;

import config.ApplicationConfig;
import org.sqlite.Function;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

public class DatabaseConnection {
    // Имя SQL-функции, которой приводим текст к нижнему регистру (см. LowerCaseFunction)
    public static final String LOWER_FUNCTION = "LOWER_UTF";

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
            // Пользовательские функции, как и PRAGMA, живут только в одном соединении
            Function.create(connection, LOWER_FUNCTION, new LowerCaseFunction(), 1, Function.FLAG_DETERMINISTIC);
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
        return connection;
    }

    /**
     * Встроенные LOWER() и LIKE в SQLite понимают регистр только у латиницы:
     * "Ленина" и "ленина" они считают разными словами. Эта функция вызывает Java toLowerCase(),
     * который работает с любыми буквами, и позволяет искать по адресу без учёта регистра прямо в SQL.
     */
    private static class LowerCaseFunction extends Function {
        @Override
        protected void xFunc() throws SQLException {
            String value = value_text(0);
            result(value == null ? null : value.toLowerCase(Locale.ROOT));
        }
    }
}
