package teamscore.airport.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/demo";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC драйвер не найден", e);
        }
    }

    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            System.out.println("✓ Подключение к базе данных успешно установлено");
        }
    }
}
