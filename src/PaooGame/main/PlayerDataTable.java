package PaooGame.main;

import PaooGame.main.Save;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class PlayerDataTable {

    public static void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS player_data (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    score INTEGER,
                    currentHealth REAL,
                    current_level INTEGER
                );
                """;
        String leaderBoard = """
                CREATE TABLE IF NOT EXISTS leaderBoard  (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    score INTEGER,
                    currentHealth REAL,
                    current_level INTEGER,
                    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
                );
                """;

        try (Connection conn = Save.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            stmt.execute(leaderBoard);
            System.out.println("Tabela player_data a fost creata (sau exista deja)");
            System.out.println("Tabela leaderBoard a fost creata (sau exista deja)");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}