/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pictionarygame;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Map;
import java.sql.*;

// Main Pictionary Game Application
public class PictionaryGame extends JFrame {
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;
    private static final int DRAWING_AREA_WIDTH = 800;
    private static final int DRAWING_AREA_HEIGHT = 600;
   
    private DrawingPanel drawingPanel;
    private JTextField guessField;
    private JTextArea chatArea;
    private JLabel currentWordLabel;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private JList<String> playersList;
    private DefaultListModel<String> playersModel;
    private JLabel playerNameLabel;
    private JLabel roundInfoLabel;
    private JLabel winnerLabel;
    private GameClient gameClient;
    private GameServer gameServer;
    private String playerName;
    private boolean isDrawer = false;
    private Timer gameTimer;
    private int timeLeft = 60;
   
    public PictionaryGame() {
        setTitle("Pictionary - Real-Time Multiplayer");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
       
        initializeUI();
        setupEventHandlers();
    }
   
    private void initializeUI() {
        setLayout(new BorderLayout());
       
        // Main panel with drawing area and sidebar
        JPanel mainPanel = new JPanel(new BorderLayout());
       
        // Drawing area
        drawingPanel = new DrawingPanel();
        drawingPanel.setGame(this); // Set reference to main game
        drawingPanel.setPreferredSize(new Dimension(DRAWING_AREA_WIDTH, DRAWING_AREA_HEIGHT));
        drawingPanel.setBorder(BorderFactory.createTitledBorder("Drawing Canvas"));
        mainPanel.add(drawingPanel, BorderLayout.CENTER);
       
        // Right sidebar
        JPanel sidePanel = createSidePanel();
        mainPanel.add(sidePanel, BorderLayout.EAST);
       
        // Top panel with game info
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);
       
        // Bottom panel with guess input
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
       
        add(mainPanel, BorderLayout.CENTER);
       
        // Menu bar
        setJMenuBar(createMenuBar());
    }
   
    // UPDATED createTopPanel with winner display
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());
       
        // Player name label
        playerNameLabel = new JLabel("Player: " + (playerName != null ? playerName : "Unknown"));
        playerNameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        playerNameLabel.setForeground(Color.BLUE);
       
        // Round info label
        roundInfoLabel = new JLabel("Waiting for game...");
        roundInfoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        roundInfoLabel.setForeground(Color.MAGENTA);
       
        // Winner label (NEW)
        winnerLabel = new JLabel("");
        winnerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        winnerLabel.setForeground(Color.GREEN);
       
        currentWordLabel = new JLabel("Word: Waiting for game to start...");
        currentWordLabel.setFont(new Font("Arial", Font.BOLD, 16));
       
        timerLabel = new JLabel("Time: 60");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setForeground(Color.RED);
       
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
       
        panel.add(playerNameLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(roundInfoLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(winnerLabel); // ADD THIS LINE
        panel.add(Box.createHorizontalStrut(15));
        panel.add(currentWordLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(timerLabel);
        panel.add(Box.createHorizontalStrut(15));
        panel.add(scoreLabel);
       
        return panel;
    }

    private JPanel createSidePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Game Info"));
       
        // Players list
        playersModel = new DefaultListModel<>();
        playersList = new JList<>(playersModel);
        playersList.setBorder(BorderFactory.createTitledBorder("Players"));
        JScrollPane playersScroll = new JScrollPane(playersList);
        playersScroll.setPreferredSize(new Dimension(280, 150));
       
        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createTitledBorder("Chat & Guesses"));
        chatScroll.setPreferredSize(new Dimension(280, 300));
       
        // Drawing tools
        JPanel toolsPanel = createToolsPanel();
       
        panel.add(playersScroll, BorderLayout.NORTH);
        panel.add(chatScroll, BorderLayout.CENTER);
        panel.add(toolsPanel, BorderLayout.SOUTH);
       
        return panel;
    }
   
    
private JPanel createToolsPanel() {
    JPanel panel = new JPanel(new GridLayout(2, 3, 5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Drawing Tools"));
   
    // Color buttons with names
    Color[] colors = {Color.BLACK, Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.ORANGE};
    String[] colorNames = {"Black", "Red", "Blue", "Green", "Yellow", "Orange"};
    
    for (int i = 0; i < colors.length; i++) {
        final Color color = colors[i]; // Make final for lambda
        JButton colorBtn = new JButton(colorNames[i]);
        colorBtn.setBackground(color);
        colorBtn.setOpaque(true);
        colorBtn.setBorderPainted(true);
        
        // Set text color for visibility
        if (color.equals(Color.BLACK) || color.equals(Color.BLUE)) {
            colorBtn.setForeground(Color.WHITE);
        } else {
            colorBtn.setForeground(Color.BLACK);
        }
        
        colorBtn.setPreferredSize(new Dimension(90, 35));
        colorBtn.setFocusable(false);
        
        // Add action listener
        colorBtn.addActionListener(e -> {
            drawingPanel.setCurrentColor(color);
            System.out.println("Color selected: " + colorNames[java.util.Arrays.asList(colors).indexOf(color)]);
        });
        
        panel.add(colorBtn);
    }
    
    return panel; // Add this line
} 
   private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());
       
        guessField = new JTextField();
        guessField.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton guessButton = new JButton("Guess!");
        guessButton.addActionListener(e -> submitGuess());
       
        JButton clearButton = new JButton("Clear Canvas");
        clearButton.addActionListener(e -> {
            if (isDrawer && gameClient != null) {
                System.out.println("Drawer clearing canvas"); // Debug
                gameClient.sendMessage("CLEAR_CANVAS:");
                drawingPanel.clearCanvas();
            } else if (!isDrawer) {
                addChatMessage("Only the drawer can clear the canvas!");
            }
        });
       
        panel.add(new JLabel("Your Guess: "), BorderLayout.WEST);
        panel.add(guessField, BorderLayout.CENTER);
       
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(guessButton);
        buttonPanel.add(clearButton);
        panel.add(buttonPanel, BorderLayout.EAST);
       
        return panel;
    }
   
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
       
        JMenu gameMenu = new JMenu("Game");
        JMenuItem hostGame = new JMenuItem("Host Game");
        JMenuItem joinGame = new JMenuItem("Join Game");
        JMenuItem exitGame = new JMenuItem("Exit");
       
        hostGame.addActionListener(e -> showHostGameDialog());
        joinGame.addActionListener(e -> showJoinGameDialog());
        exitGame.addActionListener(e -> System.exit(0));
       
        gameMenu.add(hostGame);
        gameMenu.add(joinGame);
        gameMenu.addSeparator();
        gameMenu.add(exitGame);
       
        menuBar.add(gameMenu);
        return menuBar;
    }
   
    private void setupEventHandlers() {
        guessField.addActionListener(e -> submitGuess());
       
        // Game timer
        gameTimer = new Timer(1000, e -> updateTimer());
    }
   
    // UPDATED dialog methods
    private void showHostGameDialog() {
        String name = JOptionPane.showInputDialog(this, "Enter your name:", "Host Game", JOptionPane.QUESTION_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            playerName = name.trim();
            updatePlayerName(playerName); // Update UI
            startServer();
        }
    }

    private void showJoinGameDialog() {
        String name = JOptionPane.showInputDialog(this, "Enter your name:", "Join Game", JOptionPane.QUESTION_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            playerName = name.trim();
            updatePlayerName(playerName); // Update UI
            String host = JOptionPane.showInputDialog(this, "Enter host IP (or localhost):", "Join Game", JOptionPane.QUESTION_MESSAGE);
            if (host != null && !host.trim().isEmpty()) {
                joinGame(host.trim());
            }
        }
    }
   
    private void startServer() {
        try {
            gameServer = new GameServer(this);
            gameServer.start();
           
            // Also connect as a client to own server
            gameClient = new GameClient(this, "localhost", playerName);
            gameClient.connect();
           
            addChatMessage("Game started! Waiting for players...");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to start server: " + e.getMessage());
        }
    }
   
    private void joinGame(String host) {
        try {
            gameClient = new GameClient(this, host, playerName);
            gameClient.connect();
            addChatMessage("Connected to game!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to join game: " + e.getMessage());
        }
    }
   
    private void submitGuess() {
        String guess = guessField.getText().trim();
        if (!guess.isEmpty() && gameClient != null && !isDrawer) {
            System.out.println("Sending guess: " + guess); // Debug
            gameClient.sendGuess(guess);
            guessField.setText("");
            guessField.requestFocus();
        } else if (isDrawer) {
            addChatMessage("You can't guess while drawing!");
        }
    }
   
    private void updateTimer() {
        timeLeft--;
        timerLabel.setText("Time: " + timeLeft);
       
        if (timeLeft <= 0) {
            gameTimer.stop();
            // Handle round end
            if (gameClient != null) {
                gameClient.sendMessage("ROUND_END");
            }
        }
    }
   
    public void addChatMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
   
    public void updatePlayers(java.util.List<String> players) {
        SwingUtilities.invokeLater(() -> {
            playersModel.clear();
            for (String player : players) {
                playersModel.addElement(player);
            }
        });
    }
   
    public void setCurrentWord(String word) {
        SwingUtilities.invokeLater(() -> {
            if (isDrawer) {
                currentWordLabel.setText("🎨 Draw: " + word);
                currentWordLabel.setForeground(Color.BLUE);
            } else {
                currentWordLabel.setText("🤔 Guess: " + word);
                currentWordLabel.setForeground(Color.RED);
            }
        });
    }
   
    public void setDrawer(boolean drawer) {
        this.isDrawer = drawer;
        drawingPanel.setDrawingEnabled(drawer);
        SwingUtilities.invokeLater(() -> {
            if (drawer) {
                guessField.setEnabled(false);
                guessField.setText("You are drawing this round!");
            } else {
                guessField.setEnabled(true);
                guessField.setText("");
                guessField.requestFocus();
            }
        });
    }
   
    public void startRound(int seconds) {
        timeLeft = seconds;
        gameTimer.start();
    }
   
    public void updateDrawing(java.util.List<Point> points, Color color) {
        drawingPanel.addStroke(points, color);
    }
   
    public void clearCanvasForAll() {
        SwingUtilities.invokeLater(() -> {
            drawingPanel.clearCanvas();
            addChatMessage("Canvas cleared by drawer");
        });
    }
   
    public DrawingPanel getDrawingPanel() {
        return drawingPanel;
    }
   
    public GameClient getGameClient() {
        return gameClient;
    }

    public void updatePlayerName(String name) {
        this.playerName = name;
        SwingUtilities.invokeLater(() -> {
            playerNameLabel.setText("Player: " + name);
        });
    }

    public void updateRoundInfo(int round, int wordNumber) {
        SwingUtilities.invokeLater(() -> {
            roundInfoLabel.setText("Round " + round + " - Word " + wordNumber + "/3");
        });
    }

    public void updateGameStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            roundInfoLabel.setText(status);
        });
    }

    public void displayWinner(String winnerName) {
        SwingUtilities.invokeLater(() -> {
            winnerLabel.setText("🏆 WINNER: " + winnerName + " 🏆");
            winnerLabel.setForeground(Color.RED);
            
            // Also show a popup
            JOptionPane.showMessageDialog(this, 
                "🎉 GAME COMPLETE! 🎉\n\n🏆 WINNER: " + winnerName + " 🏆", 
                "Game Over", 
                JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void clearWinner() {
        SwingUtilities.invokeLater(() -> {
            winnerLabel.setText("");
        });
    }
   public void updateScore(String playerName, int score) {
    SwingUtilities.invokeLater(() -> {
        if (playerName.equals(this.playerName)) {
            scoreLabel.setText("Score: " + score);
        }
    });
} 
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PictionaryGame().setVisible(true));
    }
    
}

// FIXED Database Class
class GameDatabase {
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root"; 
    
    // THIS IS THE MISSING DECLARATION! Add this line here:
    private Connection connection; 
    
    public GameDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // First attempt to connect to the server to ensure database exists
            // Using different URL to avoid connecting to a specific DB before it's created
            String serverUrl = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            Connection tempConn = DriverManager.getConnection(serverUrl, DB_USER, DB_PASSWORD);
            Statement stmt = tempConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS pictionary_game");
            stmt.close();
            tempConn.close();

            // Now connect to the specific database
            String dbUrl = "jdbc:mysql://localhost:3306/pictionary_game?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            connection = DriverManager.getConnection(dbUrl, DB_USER, DB_PASSWORD);
            
            System.out.println("✅ Database connected successfully!");
            createTables();
        } catch (Exception e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
            e.printStackTrace(); // Keep this for detailed error output
        }
    }
    

    private void createTables() {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot create tables: Database connection is not active.");
                return;
            }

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
            
            // Updated game_sessions table with winner
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS game_sessions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    session_name VARCHAR(100),
                    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    end_time TIMESTAMP NULL,
                    winner_name VARCHAR(50),
                    total_rounds INT DEFAULT 3
                )
            """);
            
            // New word_results table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS word_results (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    session_id INT,
                    round_number INT,
                    word_number INT,
                    word VARCHAR(50),
                    drawer_name VARCHAR(50),
                    winner_name VARCHAR(50),
                    duration INT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (session_id) REFERENCES game_sessions(id)
                )
            """);
            
            // NEW TABLE: Game players with winner info
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS game_players (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    session_id INT,
                    player_name VARCHAR(50),
                    is_winner BOOLEAN DEFAULT FALSE,
                    final_score INT DEFAULT 0,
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

    public int createOrGetPlayer(String playerName) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot create/get player: Database connection is not active.");
                return -1;
            }
            PreparedStatement selectStmt = connection.prepareStatement(
                "SELECT id FROM players WHERE name = ?"
            );
            selectStmt.setString(1, playerName);
            ResultSet rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("📋 Found existing player: " + playerName);
                return rs.getInt("id");
            }
            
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
    
    public int createGameSession(String sessionName) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot create game session: Database connection is not active.");
                return -1;
            }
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
    
    public void saveWordResult(int sessionId, int roundNumber, int wordNumber, String word, 
                              String drawerName, String winnerName, int duration) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot save word result: Database connection is not active.");
                return;
            }
            PreparedStatement stmt = connection.prepareStatement("""
                INSERT INTO word_results (session_id, round_number, word_number, word, drawer_name, winner_name, duration)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """);
            stmt.setInt(1, sessionId);
            stmt.setInt(2, roundNumber);
            stmt.setInt(3, wordNumber);
            stmt.setString(4, word);
            stmt.setString(5, drawerName);
            stmt.setString(6, winnerName);
            stmt.setInt(7, duration);
            stmt.executeUpdate();
            
            System.out.println("💾 Saved Round " + roundNumber + " Word " + wordNumber + ": " + word + " (Winner: " + winnerName + ")");
        } catch (SQLException e) {
            System.err.println("❌ Error saving word result: " + e.getMessage());
        }
    }

    public void saveGameWinner(int sessionId, String winnerName) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot save game winner: Database connection is not active.");
                return;
            }
            PreparedStatement stmt = connection.prepareStatement(
                "UPDATE game_sessions SET winner_name = ? WHERE id = ?"
            );
            stmt.setString(1, winnerName);
            stmt.setInt(2, sessionId);
            stmt.executeUpdate();
            
            System.out.println("🏆 Game winner saved: " + winnerName);
        } catch (SQLException e) {
            System.err.println("❌ Error saving game winner: " + e.getMessage());
        }
    }

    public void endGameSession(int sessionId) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot end game session: Database connection is not active.");
                return;
            }
            PreparedStatement stmt = connection.prepareStatement(
                "UPDATE game_sessions SET end_time = CURRENT_TIMESTAMP WHERE id = ?"
            );
            stmt.setInt(1, sessionId);
            stmt.executeUpdate();
            
            System.out.println("🔒 Game session ended");
        } catch (SQLException e) {
            System.err.println("❌ Error ending game session: " + e.getMessage());
        }
    }

    // NEW METHOD: Save all players in game with winner status
    public void saveGamePlayer(int sessionId, String playerName, boolean isWinner, int finalScore) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot save game player: Database connection is not active.");
                return;
            }
            PreparedStatement stmt = connection.prepareStatement("""
                INSERT INTO game_players (session_id, player_name, is_winner, final_score)
                VALUES (?, ?, ?, ?)
            """);
            stmt.setInt(1, sessionId);
            stmt.setString(2, playerName);
            stmt.setBoolean(3, isWinner);
            stmt.setInt(4, finalScore);
            stmt.executeUpdate();
            
            System.out.println("👥 Saved game player: " + playerName + " (Winner: " + isWinner + ", Score: " + finalScore + ")");
        } catch (SQLException e) {
            System.err.println("❌ Error saving game player: " + e.getMessage());
        }
    }
    
    public void updatePlayerStats(String playerName, boolean won, int score) {
        try {
            // Check if connection is null before using it
            if (connection == null || connection.isClosed()) {
                System.err.println("❌ Cannot update player stats: Database connection is not active.");
                return;
            }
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

// Drawing Panel Component
class DrawingPanel extends JPanel {
    private java.util.List<Stroke> strokes = new CopyOnWriteArrayList<>();
    private java.util.List<Point> currentStroke = new ArrayList<>();
    private Color currentColor = Color.BLACK;
    private boolean drawingEnabled = false;
    private boolean drawing = false;
    private PictionaryGame game;
   
    public DrawingPanel() {
        setBackground(Color.WHITE);
        setupMouseListeners();
    }
   
    private void setupMouseListeners() {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (drawingEnabled) {
                    drawing = true;
                    currentStroke = new ArrayList<>();
                    currentStroke.add(e.getPoint());
                }
            }
           
            @Override
            public void mouseReleased(MouseEvent e) {
                if (drawingEnabled && drawing) {
                    drawing = false;
                    if (!currentStroke.isEmpty()) {
                        Stroke stroke = new Stroke(new ArrayList<>(currentStroke), currentColor);
                        strokes.add(stroke);
                       
                        // Send complete stroke to other players
                        if (game != null && game.getGameClient() != null) {
                            game.getGameClient().sendDrawing(currentStroke, currentColor);
                            // Signal end of stroke for proper gap handling
                            game.getGameClient().sendMessage("STROKE_END:");
                        }
                    }
                    currentStroke.clear();
                }
            }
           
            @Override
            public void mouseDragged(MouseEvent e) {
                if (drawingEnabled && drawing) {
                    currentStroke.add(e.getPoint());
                   
                    // Send real-time drawing data
                    if (game != null && game.getGameClient() != null) {
                        game.getGameClient().sendDrawingPoint(e.getPoint(), currentColor);
                    }
                   
                    repaint();
                }
            }
        };
       
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }
   
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
       
        // Draw completed strokes
        for (Stroke stroke : strokes) {
            g2d.setColor(stroke.color);
            drawStroke(g2d, stroke.points);
        }
       
        // Draw current network stroke (for real-time updates from other players)
        if (!currentNetworkStroke.isEmpty()) {
            g2d.setColor(currentNetworkColor);
            drawStroke(g2d, currentNetworkStroke);
        }
       
        // Draw current local stroke (for the drawer)
        if (drawing && !currentStroke.isEmpty()) {
            g2d.setColor(currentColor);
            drawStroke(g2d, currentStroke);
        }
       
        g2d.dispose();
    }
   
    private void drawStroke(Graphics2D g2d, java.util.List<Point> points) {
        if (points.size() < 2) return;
       
        for (int i = 1; i < points.size(); i++) {
            Point p1 = points.get(i - 1);
            Point p2 = points.get(i);
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }
   
    public void setCurrentColor(Color color) {
        this.currentColor = color;
    }
   
    public void setDrawingEnabled(boolean enabled) {
        this.drawingEnabled = enabled;
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR) :
                           Cursor.getDefaultCursor());
    }
   
    public void clearCanvas() {
        strokes.clear();
        currentNetworkStroke.clear();
        repaint();
    }
   
    public void clearCanvasFromNetwork() {
        SwingUtilities.invokeLater(() -> {
            strokes.clear();
            currentNetworkStroke.clear();
            repaint();
        });
    }
   
    public void addStroke(java.util.List<Point> points, Color color) {
        SwingUtilities.invokeLater(() -> {
            strokes.add(new Stroke(new ArrayList<>(points), color));
            repaint();
        });
    }
   
    private java.util.List<Point> currentNetworkStroke = new ArrayList<>();
    private Color currentNetworkColor = Color.BLACK;
   
    public void addDrawingPoint(Point point, Color color) {
        SwingUtilities.invokeLater(() -> {
            // Check if this is a new stroke (different color or significant gap)
            if (currentNetworkStroke.isEmpty() || !currentNetworkColor.equals(color)) {
                // Start new stroke
                if (!currentNetworkStroke.isEmpty()) {
                    strokes.add(new Stroke(new ArrayList<>(currentNetworkStroke), currentNetworkColor));
                }
                currentNetworkStroke.clear();
                currentNetworkColor = color;
            }
           
            currentNetworkStroke.add(point);
           
            // Create a temporary stroke for real-time display
            java.util.List<Stroke> tempStrokes = new ArrayList<>(strokes);
            if (!currentNetworkStroke.isEmpty()) {
                tempStrokes.add(new Stroke(new ArrayList<>(currentNetworkStroke), currentNetworkColor));
            }
           
            // Force repaint with current data
            repaint();
        });
    }
   
    public void finishNetworkStroke() {
        SwingUtilities.invokeLater(() -> {             if (!currentNetworkStroke.isEmpty()) {
                strokes.add(new Stroke(new ArrayList<>(currentNetworkStroke), currentNetworkColor));
                currentNetworkStroke.clear();
                repaint();
            }
        });
    }
   
    public void setGame(PictionaryGame game) {
        this.game = game;
    }
   
    private static class Stroke {
        final java.util.List<Point> points;
        final Color color;
       
        Stroke(java.util.List<Point> points, Color color) {
            this.points = points;
            this.color = color;
        }
    }
}

// Game Client for network communication
class GameClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private PictionaryGame game;
    private String playerName;
    private String host;
   
    public GameClient(PictionaryGame game, String host, String playerName) {
        this.game = game;
        this.host = host;
        this.playerName = playerName;
    }
   
    public void connect() throws IOException {
        socket = new Socket(host, 12345);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
       
        // Send player name
        out.println("JOIN:" + playerName);
       
        // Start listening for messages
        Thread listenerThread = new Thread(this::listen);
        listenerThread.setDaemon(true);
        listenerThread.start();
    }
   
    private void listen() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                handleMessage(message);
            }
        } catch (IOException e) {
            game.addChatMessage("Disconnected from server");
        }
    }
   
    
private void handleMessage(String message) {
    String[] parts = message.split(":", 2);
    String command = parts[0];
    String data = parts.length > 1 ? parts[1] : "";
   
    switch (command) {
        case "CHAT":
            game.addChatMessage(data);
            break;
        case "PLAYERS":
            String[] players = data.split(",");
            game.updatePlayers(Arrays.asList(players));
            break;
        case "WORD":
            game.setCurrentWord(data);
            break;
        case "DRAWER":
            game.setDrawer(Boolean.parseBoolean(data));
            break;
        case "START_ROUND":
            game.startRound(Integer.parseInt(data));
            break;
        case "ROUND_INFO":
            String[] roundData = data.split(",");
            if (roundData.length == 2) {
                game.updateRoundInfo(Integer.parseInt(roundData[0]), Integer.parseInt(roundData[1]));
            }
            break;
        case "GAME_STATUS":
            game.updateGameStatus(data);
            break;
        case "WINNER":
            game.displayWinner(data);
            break;
        case "CLEAR_WINNER":
            game.clearWinner();
            break;
        // ADD THIS NEW CASE:
        case "SCORE":
            String[] scoreData = data.split(",");
            if (scoreData.length == 2) {
                game.updateScore(scoreData[0], Integer.parseInt(scoreData[1]));
            }
            break;
        case "DRAWING":
            parseDrawingData(data);
            break;
        case "DRAW_POINT":
            parseDrawingPoint(data);
            break;
        case "STROKE_END":
            game.getDrawingPanel().finishNetworkStroke();
            break;
        case "CLEAR_CANVAS":
            game.clearCanvasForAll();
            break;
        case "ROUND_WIN":
            game.addChatMessage("🎉 " + data);
            break;
    }
}
   
    private void parseDrawingPoint(String data) {
        String[] parts = data.split(";");
        if (parts.length < 2) return;
       
        String[] coords = parts[0].split(",");
        String[] colorParts = parts[1].split(",");
       
        if (coords.length == 2 && colorParts.length == 3) {
            try {
                Point point = new Point(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]));
                Color color = new Color(
                    Integer.parseInt(colorParts[0]),
                    Integer.parseInt(colorParts[1]),
                    Integer.parseInt(colorParts[2])
                );
                game.getDrawingPanel().addDrawingPoint(point, color);
            } catch (NumberFormatException e) {
                System.err.println("Error parsing drawing point: " + e.getMessage());
            }
        }
    }
   
    private void parseDrawingData(String data) {
        // Simple format: x1,y1;x2,y2;...;r,g,b
        String[] parts = data.split(";");
        if (parts.length < 2) return;
       
        java.util.List<Point> points = new ArrayList<>();
        for (int i = 0; i < parts.length - 1; i++) {
            String[] coords = parts[i].split(",");
            if (coords.length == 2) {
                try {
                    points.add(new Point(Integer.parseInt(coords[0]), Integer.parseInt(coords[1])));
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing coordinate: " + e.getMessage());
                }
            }
        }
       
        // Parse color
        String[] colorParts = parts[parts.length - 1].split(",");
        if (colorParts.length == 3) {
            try {
                Color color = new Color(
                    Integer.parseInt(colorParts[0]),
                    Integer.parseInt(colorParts[1]),
                    Integer.parseInt(colorParts[2])
                );
                game.updateDrawing(points, color);
            } catch (NumberFormatException e) {
                System.err.println("Error parsing color: " + e.getMessage());
            }
        }
    }
   
    public void sendGuess(String guess) {
        if (out != null) {
            out.println("GUESS:" + guess);
        }
    }
   
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
   
    public void sendDrawing(java.util.List<Point> points, Color color) {
        if (out != null && !points.isEmpty()) {
            StringBuilder sb = new StringBuilder("DRAWING:");
            for (Point p : points) {
                sb.append(p.x).append(",").append(p.y).append(";");
            }
            sb.append(color.getRed()).append(",")
              .append(color.getGreen()).append(",")
              .append(color.getBlue());
            out.println(sb.toString());
        }
    }
   
    public void sendDrawingPoint(Point point, Color color) {
        if (out != null) {
            String message = "DRAW_POINT:" + point.x + "," + point.y + ";" +
                           color.getRed() + "," + color.getGreen() + "," + color.getBlue();
            out.println(message);
        }
    }
}

// Modified Game Server with 3 rounds, 3 words per round
class GameServer extends Thread {
    private ServerSocket serverSocket;
    private java.util.List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private PictionaryGame game;
    private String[] words = {"cat", "house", "car", "tree", "sun", "book", "phone", "computer", "flower", "bird", "dog", "fish", "chair", "table", "window", "door", "apple", "ball", "star", "moon"};
    private Random random = new Random();
    private int currentDrawerIndex = 0;
    private String currentWord = "";
    private boolean gameInProgress = false;
    private ClientHandler currentDrawer = null;
    
    // NEW GAME STRUCTURE FIELDS
    private GameDatabase database;
    private int currentSessionId = -1;
    private int currentRound = 0; // Current round (1, 2, or 3)
    private int wordsInCurrentRound = 0; // Words completed in current round (0, 1, 2, or 3)
    private int totalWordsPlayed = 0; // Total words played (0-9)
    private Map<String, Integer> playerScores = new ConcurrentHashMap<>();
    private boolean gameCompleted = false;
    
    public GameServer(PictionaryGame game) throws IOException {
        this.game = game;
        this.serverSocket = new ServerSocket(12345);
        
        // Initialize database
        try {
            this.database = new GameDatabase();
            this.currentSessionId = database.createGameSession("Pictionary Game " + System.currentTimeMillis());
            System.out.println("🚀 Game server started with database support!");
        } catch (Exception e) {
            System.err.println("❌ Database initialization failed: " + e.getMessage());
            System.out.println("⚠️ Game will continue without database support");
        }
    }
    
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this);
                clients.add(handler);
                handler.start();
            }
        } catch (IOException e) {
            if (!Thread.currentThread().isInterrupted()) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.send(message);
            }
        }
    }
    
    public synchronized void broadcastToAll(String message) {
        for (ClientHandler client : clients) {
            client.send(message);
        }
    }
    
    public synchronized void updatePlayersList() {
        StringBuilder sb = new StringBuilder("PLAYERS:");
        for (int i = 0; i < clients.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(clients.get(i).getPlayerName());
        }
        broadcastToAll(sb.toString());
        
        // Clear winner display when new game starts
        if (!gameCompleted && !gameInProgress) {
            broadcastToAll("CLEAR_WINNER:");
        }
        
        // Start game if we have at least 2 players and game not in progress
        if (clients.size() >= 2 && !gameInProgress && !gameCompleted) {
            startNewWord();
        }
    }
    
    // UPDATED startNewWord() method (renamed from startNewRound)
    public synchronized void startNewWord() {
        if (clients.isEmpty() || gameCompleted) return;
        
        // Check if we need to start a new round
        if (wordsInCurrentRound == 0) {
            currentRound++;
            if (currentRound > 3) {
                endGame(); // Game is complete after 3 rounds
                return;
            }
            // Send round start info to UI instead of chat
            broadcastToAll("GAME_STATUS:Round " + currentRound + " Starting!");
        }
        
        gameInProgress = true;
        wordsInCurrentRound++;
        totalWordsPlayed++;
        currentWord = getRandomWord();
        
        // Set current drawer
        ClientHandler drawer = clients.get(currentDrawerIndex % clients.size());
        currentDrawer = drawer;
        
        // DATABASE: Register drawer if not exists
        if (database != null) {
            database.createOrGetPlayer(drawer.getPlayerName());
        }
        
        // Send round info to UI
        broadcastToAll("ROUND_INFO:" + currentRound + "," + wordsInCurrentRound);
        
        // Send word ONLY to drawer
        drawer.send("WORD:" + currentWord);
        drawer.send("DRAWER:true");
        
        // Send hidden word to guessers
        String hiddenWord = "_ ".repeat(currentWord.length()).trim();
        for (ClientHandler client : clients) {
            if (client != drawer) {
                client.send("WORD:" + hiddenWord + " (" + currentWord.length() + " letters)");
                client.send("DRAWER:false");
                
                // DATABASE: Register guesser if not exists
                if (database != null) {
                    database.createOrGetPlayer(client.getPlayerName());
                }
            }
        }
        
        // Start timer
        broadcastToAll("START_ROUND:60");
        broadcastToAll("CHAT:" + drawer.getPlayerName() + " is drawing: " + currentWord.length() + " letters");
        
        System.out.println("📝 Round " + currentRound + " Word " + wordsInCurrentRound + ": " + currentWord + " (Drawer: " + drawer.getPlayerName() + ")");
        
        // Move to next drawer for next word
        currentDrawerIndex++;
    }
    
    public synchronized ClientHandler getCurrentDrawer() {
        return currentDrawer;
    }
    
    public synchronized void endWord() {
        gameInProgress = false;
        broadcastToAll("CHAT:Word ended! The word was: " + currentWord);
        
        // Check if round is complete
        if (wordsInCurrentRound >= 3) {
            endRound();
        } else {
            // Start next word after delay
            new Thread(() -> {
                try {
                    Thread.sleep(2000); // 2 second delay
                    startNewWord();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
    
    public synchronized void endRound() {
        wordsInCurrentRound = 0; // Reset words counter for next round
        
        // Show current scores
        showCurrentScores();
        
        if (currentRound >= 3) {
            endGame();
        } else {
            broadcastToAll("CHAT:🎯 Round " + currentRound + " completed! Starting next round in 3 seconds...");
            
            // Start next round after delay
            new Thread(() -> {
                try {
                    Thread.sleep(3000); // 3 second delay
                    startNewWord();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
    
    // UPDATED endGame() method in GameServer class
public synchronized void endGame() {
    gameCompleted = true;
    gameInProgress = false;
    
    // Determine winner
    String winner = determineWinner();
    
    // Save game results to database
    if (database != null && winner != null) {
        // Save winner to game_sessions
        database.saveGameWinner(currentSessionId, winner);
        
        // IMPORTANT: Save ALL players with their scores and winner status
        for (ClientHandler client : clients) {
            String playerName = client.getPlayerName();
            int finalScore = playerScores.getOrDefault(playerName, 0);
            boolean isWinner = playerName.equals(winner);
            
            // Save to game_players table
            database.saveGamePlayer(currentSessionId, playerName, isWinner, finalScore);
            
            // Update overall player stats
            database.updatePlayerStats(playerName, isWinner, finalScore);
            
            System.out.println("💾 Saved player: " + playerName + 
                             " (Winner: " + isWinner + 
                             ", Score: " + finalScore + ")");
        }
        
        // Mark session as ended
        database.endGameSession(currentSessionId);
        
        System.out.println("✅ All game data saved successfully!");
    }
    
    // Send winner to UI
    broadcastToAll("WINNER:" + winner);
    
    // Update UI
    broadcastToAll("GAME_STATUS:🏆 GAME COMPLETE! Winner: " + winner);
    broadcastToAll("CHAT:🏆 === GAME COMPLETE ===");
    broadcastToAll("CHAT:🥇 WINNER: " + winner + "!");
    showFinalScores();
    
    System.out.println("🏆 Game completed! Winner: " + winner);
}
    private String determineWinner() {
        String winner = null;
        int highestScore = -1;
        
        for (Map.Entry<String, Integer> entry : playerScores.entrySet()) {
            if (entry.getValue() > highestScore) {
                highestScore = entry.getValue();
                winner = entry.getKey();
            }
        }
        
        return winner;
    }
    
    private void showCurrentScores() {
        broadcastToAll("CHAT:📊 === CURRENT SCORES ===");
        playerScores.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(entry -> {
                broadcastToAll("CHAT:" + entry.getKey() + ": " + entry.getValue() + " points");
            });
    }
    
    private void showFinalScores() {
        broadcastToAll("CHAT:📊 === FINAL SCORES ===");
        playerScores.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(entry -> {
                broadcastToAll("CHAT:" + entry.getKey() + ": " + entry.getValue() + " points");
            });
    }
    
    
public synchronized boolean checkGuess(String guess, ClientHandler guesser) {
    System.out.println("Checking guess: " + guess + " against: " + currentWord);
    
    if (currentWord.equalsIgnoreCase(guess.trim())) {
        String winMessage = guesser.getPlayerName() + " guessed correctly! The word was: " + currentWord;
        broadcastToAll("CHAT:🎉 " + winMessage);
        
        // Update scores
        String playerName = guesser.getPlayerName();
        int newScore = playerScores.getOrDefault(playerName, 0) + 10;
        playerScores.put(playerName, newScore);
        
        // SEND SCORE UPDATE TO ALL CLIENTS
        broadcastToAll("SCORE:" + playerName + "," + newScore);
        
        // DATABASE: Save word result and update stats
        if (database != null) {
            try {
                database.saveWordResult(currentSessionId, currentRound, wordsInCurrentRound, 
                                      currentWord, currentDrawer.getPlayerName(), guesser.getPlayerName(), 60);
                
                database.updatePlayerStats(guesser.getPlayerName(), true, 10);
                
                System.out.println("💾 Word data saved successfully!");
                
            } catch (Exception e) {
                System.err.println("❌ Error saving word data: " + e.getMessage());
            }
        }
        
        endWord();
        return true;
    } else {
        // Show the guess to everyone
        broadcastToAll("CHAT:" + guesser.getPlayerName() + " guessed: " + guess);
        guesser.send("CHAT:❌ Wrong! Try again.");
        
        // Check for close guesses
        if (isCloseGuess(guess.trim(), currentWord)) {
            broadcastToAll("CHAT:💡 " + guesser.getPlayerName() + " is getting close!");
            guesser.send("CHAT:🔥 You're getting warmer!");
        }
    }
    return false;
}
    
    private boolean isCloseGuess(String guess, String word) {
        return guess.length() == word.length() ||
               (guess.length() > 0 && word.length() > 0 &&
                guess.toLowerCase().charAt(0) == word.toLowerCase().charAt(0));
    }
    
    public synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
        updatePlayersList();
    }
    
    public String getRandomWord() {
        return words[random.nextInt(words.length)];
    }
    
    public GameDatabase getDatabase() {
        return database;
    }
}

// UPDATED Client Handler for server
class ClientHandler extends Thread {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameServer server;
    private String playerName;
   
    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }
   
    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
           
            String message;
            while ((message = in.readLine()) != null) {
                handleMessage(message);
            }
        } catch (IOException e) {
            System.err.println("Client disconnected: " + playerName);
        } finally {
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
   
    // UPDATED handleMessage method
    private void handleMessage(String message) {
        System.out.println("Server received: " + message); // Debug
        String[] parts = message.split(":", 2);
        String command = parts[0];
        String data = parts.length > 1 ? parts[1] : "";
       
        switch (command) {
            case "JOIN":
                playerName = data;
                
                // DATABASE: Register player when they join
                if (server.getDatabase() != null) {
                    try {
                        server.getDatabase().createOrGetPlayer(playerName);
                        System.out.println("📝 Player registered in database: " + playerName);
                    } catch (Exception e) {
                        System.err.println("❌ Error registering player: " + e.getMessage());
                    }
                }
                
                server.broadcast("CHAT:" + playerName + " joined the game!", this);
                server.updatePlayersList();
                break;
                
            case "GUESS":
                System.out.println("Processing guess from: " + playerName); // Debug
                // Check if this player is the current drawer
                if (server.getCurrentDrawer() != this) {
                    server.checkGuess(data, this);
                } else {
                    send("CHAT:You can't guess while drawing!");
                }
                break;
                
            case "DRAWING":
                server.broadcast("DRAWING:" + data, this);
                break;
                
            case "DRAW_POINT":
                server.broadcast("DRAW_POINT:" + data, this);
                break;
                
            case "CLEAR_CANVAS":
                System.out.println("Broadcasting clear canvas"); // Debug
                server.broadcast("CLEAR_CANVAS:" + data, this);
                break;
                
            case "STROKE_END":
                System.out.println("Broadcasting stroke end"); // Debug
                server.broadcast("STROKE_END:" + data, this);
                break;
                
            case "ROUND_END":
                // Handle word end from timer
                server.endWord(); // Changed from endRound() to endWord()
                break;
        }
    }
   
    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }
   
    public String getPlayerName() {
        return playerName != null ? playerName : "Unknown";
    }
}

