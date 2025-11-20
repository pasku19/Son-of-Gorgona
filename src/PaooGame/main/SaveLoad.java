package PaooGame.main;

import PaooGame.entitati.Player;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaveLoad {

    public static void savePlayer(Player player, int currentLevel) {
        String sql = "INSERT INTO player_data (currentHealth, score, current_level) VALUES (?, ?, ?)";

        try (Connection conn = Save.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setFloat(1, player.getHp());
            pstmt.setInt(2, player.getScore());
            pstmt.setInt(3, currentLevel);

            pstmt.executeUpdate();
            System.out.println("Datele jucătorului au fost salvate.");

            addToLeaderboard(player.getScore(), currentLevel);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static PlayerData loadLastPlayerData() {
        System.out.println("Load last player data");
        String sql = "SELECT currentHealth, score, current_level FROM player_data ORDER BY id DESC LIMIT 1";

        try (Connection conn = Save.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                float currentHealth = rs.getFloat("currentHealth");
                int score = rs.getInt("score");
                int currentLevel = rs.getInt("current_level");

                return new PlayerData(currentHealth, score, currentLevel);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public static void addToLeaderboard( int score, int current_level) {
        String sql = "INSERT INTO leaderboard ( score, current_level) VALUES (?, ?)";

        try (Connection conn = Save.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, score);
            pstmt.setInt(2, current_level);

            pstmt.executeUpdate();
            System.out.println("Scor adăugat în leaderboard.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static List<LeaderboardEntry> getLeaderboard(int limit) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        String sql = "SELECT  score, current_level, timestamp FROM leaderboard ORDER BY score DESC LIMIT ?";

        try (Connection conn = Save.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int score = rs.getInt("score");
                int current_level = rs.getInt("current_level");
                String timestamp = rs.getString("timestamp");

                entries.add(new LeaderboardEntry( score, current_level, timestamp));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return entries;
    }


    public static class PlayerData {
        public float currentHealth;
        public int score;
        public int currentLevel;

        public PlayerData(float currentHealth, int score, int currentLevel) {
            this.currentHealth = currentHealth;
            this.score = score;
            this.currentLevel = currentLevel;
        }
    }
    public static class LeaderboardEntry {
        public int score;
        public int level;
        public String timestamp;

        public LeaderboardEntry( int score, int level, String timestamp) {
            this.score = score;
            this.level = level;
            this.timestamp = timestamp;
        }
    }
}
