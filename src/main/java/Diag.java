import db.DatabaseConnection;

import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Enumeration;

// ВРЕМЕННЫЙ класс для диагностики. После проверки удалить (System.out в итоговом коде запрещён ТЗ)
public class Diag {
    public static void main(String[] args) throws Exception {
        ClassLoader loader = Diag.class.getClassLoader();

        Enumeration<URL> found = loader.getResources("schema.sql");
        while (found.hasMoreElements()) {
            System.out.println("schema.sql found: " + found.nextElement());
        }
        String schema = new String(loader.getResourceAsStream("schema.sql").readAllBytes(), StandardCharsets.UTF_8);
        System.out.println("schema.sql contains price_per_month: " + schema.contains("price_per_month"));

        File dbFile = new File("agency.db");
        System.out.println("DB file: " + dbFile.getAbsolutePath() + ", deleted now: " + dbFile.delete());

        db.DatabaseInitializer.init();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("PRAGMA table_info(apartments)")) {
            System.out.println("Columns of apartments:");
            while (resultSet.next()) {
                System.out.println("  " + resultSet.getString("name"));
            }
        }
    }
}