/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pictionarygame;

/**
 *
 * @author Dhanushya
 */


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDatabase {
    // CHANGE THESE TO MATCH YOUR MYSQL SETUP
    private static final String DB_URL = "jdbc:mysql://localhost:3306/pictionary_game";
    private static final String DB_USER = "root";  // Change if you created a different user
    private static final String DB_PASSWORD = "your_mysql_password";  // Put your MySQL password here
    
    private Connection connection;
    
    public GameDatabase() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✅ Database connected successfully!");
            createTables();
        } catch (Exception e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
        }
    }
    
    private void createTables() {
        try {
            Statement stmt = connection.createStatement();
            
            // Players table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS players (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(50) UNIQUE NOT NULL,
                    total_score INT DEFAULT 0,
                    games_played INT DEFAULT 0,
                    games_won INT DEFAULT 0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Game sessions table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS game_sessions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    session_name VARCHAR(100),
                    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    end_time TIMESTAMP NULL,
                    total_rounds INT DEFAULT 0
                )
            """);
            
            // Game rounds table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS game_rounds (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    session_id INT,
                    round_number INT,
                    word VARCHAR(50),
                    drawer_name VARCHAR(50),
                    winner_name VARCHAR(50),
                    round_duration INT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (session_id) REFERENCES game_sessions(id)
                )
            """);
            
            stmt.close();
            System.out.println("✅ Database tables created successfully!");
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating tables: " + e.getMessage());
        }
    }
    
    // Create or get existing player
    public int createOrGetPlayer(String playerName) {
        try {
            // Check if player exists
            PreparedStatement selectStmt = connection.prepareStatement(
                "SELECT id FROM players WHERE name = ?"
            );
            selectStmt.setString(1, playerName);
            ResultSet rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("📋 Found existing player: " + playerName);
                return rs.getInt("id");
            }
            
            // Create new player
            PreparedStatement insertStmt = connection.prepareStatement(
                "INSERT INTO players (name) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS
            );
            insertStmt.setString(1, playerName);
            insertStmt.executeUpdate();
            
            ResultSet keys = insertStmt.getGeneratedKeys();
            if (keys.next()) {
                System.out.println("✨ Created new player: " + playerName);
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error with player: " + e.getMessage());
        }
        return -1;
    }
    
    // Create new game session
    public int createGameSession(String sessionName) {
        try {
            PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO game_sessions (session_name) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS
            );
            stmt.setString(1, sessionName);
            stmt.executeUpdate();
            
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int sessionId = keys.getInt(1);
                System.out.println("🎮 Created game session: " + sessionName + " (ID: " + sessionId + ")");
                return sessionId;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error creating session: " + e.getMessage());
        }
        return -1;
    }
    
    // Save a game round
    public void saveRound(int sessionId, int roundNumber, String word, 
                         String drawerName, String winnerName, int duration) {
        try {
            PreparedStatement stmt = connection.prepareStatement("""
                INSERT INTO game_rounds (session_id, round_number, word, drawer_name, winner_name, round_duration)
                VALUES (?, ?, ?, ?, ?, ?)
            """);
            stmt.setInt(1, sessionId);
            stmt.setInt(2, roundNumber);
            stmt.setString(3, word);
            stmt.setString(4, drawerName);
            stmt.setString(5, winnerName);
            stmt.setInt(6, duration);
            stmt.executeUpdate();
            
            System.out.println("💾 Saved round " + roundNumber + ": " + word + " (Winner: " + winnerName + ")");
        } catch (SQLException e) {
            System.err.println("❌ Error saving round: " + e.getMessage());
        }
    }
    
    // Update player statistics
    public void updatePlayerStats(String playerName, boolean won, int score) {
        try {
            PreparedStatement stmt = connection.prepareStatement("""
                UPDATE players 
                SET total_score = total_score + ?, 
                    games_played = games_played + 1,
                    games_won = games_won + ?
                WHERE name = ?
            """);
            stmt.setInt(1, score);
            stmt.setInt(2, won ? 1 : 0);
            stmt.setString(3, playerName);
            stmt.executeUpdate();
            
            System.out.println("📊 Updated stats for " + playerName + " (Score: +" + score + ", Won: " + won + ")");
        } catch (SQLException e) {
            System.err.println("❌ Error updating player stats: " + e.getMessage());
        }
    }
    
    // Get leaderboard
    public List<String> getLeaderboard(int limit) {
        List<String> leaderboard = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement("""
                SELECT name, total_score, games_played, games_won
                FROM players 
                WHERE games_played > 0
                ORDER BY total_score DESC, games_won DESC
                LIMIT ?
            """);
            stmt.setInt(1, limit);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String entry = String.format("%s - Score: %d, Wins: %d/%d", 
                    rs.getString("name"), 
                    rs.getInt("total_score"),
                    rs.getInt("games_won"),
                    rs.getInt("games_played"));
                leaderboard.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting leaderboard: " + e.getMessage());
        }
        return leaderboard;
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing database: " + e.getMessage());
        }
    }
}
