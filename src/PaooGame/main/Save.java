package PaooGame.main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Save {
    private static final String URL = "jdbc:sqlite:game_save.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load SQLite JDBC driver", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}