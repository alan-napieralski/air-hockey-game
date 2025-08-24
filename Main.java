import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;

public class Main {
    // Game constants
    private static final int ARENA_WIDTH = 1600;
    private static final int ARENA_HEIGHT = 800;
    private static final int WINNING_SCORE = 6;
    private static final double FRICTION = 0.998;
    private static final int MALLET_SPEED = 12;
    private static final double MIN_SPEED = 0.1;
    private static final double MAX_SPEED = 15.0;
    
    // Boundary constants
    private static final double LEFT_WALL = 250;
    private static final double RIGHT_WALL = 1350;
    private static final double TOP_WALL = 200;
    private static final double BOTTOM_WALL = 700;
    private static final double GATE_TOP = 310;
    private static final double GATE_BOTTOM = 590;
    private static final double LEFT_GOAL = 140;
    private static final double RIGHT_GOAL = 1460;
    
    // Game state
    private static GameArena arena;
    private static Ball player1, player2, puck;
    private static Text topPanel, scoreLeft, scoreRight;
    private static int score1 = 0, score2 = 0;
    private static double puckSpeedX = 0.0, puckSpeedY = 0.0;
    private static int lastHit = 0; // 0 = player1, 1 = player2
    private static boolean soundEnabled = true;
    private static boolean gameStarted = false;
    
    public static void main(String[] args) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        initializeGame();
        gameLoop();
    }
    
    private static void initializeGame() {
        // Create arena
        arena = new GameArena(ARENA_WIDTH, ARENA_HEIGHT);
        
        // Create arena elements
        createArenaElements();
        
        // Create players and puck
        player1 = new Ball(400, 450, 100, "RED", 1);
        player2 = new Ball(1200, 450, 100, "BLUE", 1);
        puck = new Ball(800, 450, 40, "BLACK", 1);
        
        arena.addBall(player1);
        arena.addBall(player2);
        arena.addBall(puck);
        
        // Create UI elements
        createUIElements();
    }
    
    private static void createArenaElements() {
        // Arena borders and field
        Rectangle border = new Rectangle(200, 150, 1200, 600, "BLUE");
        Rectangle whiteArea = new Rectangle(220, 170, 1160, 560, "WHITE");
        Line middleLine = new Line(800, 170, 800, 730, 2, "BLUE");
        Ball centerCircleOutline = new Ball(800, 450, 150, "BLUE");
        Ball centerCircleInside = new Ball(800, 450, 148, "WHITE");
        
        arena.addRectangle(border);
        arena.addRectangle(whiteArea);
        arena.addLine(middleLine);
        arena.addBall(centerCircleOutline);
        arena.addBall(centerCircleInside);
        
        // Goal gates
        Line leftGate = new Line(225, GATE_TOP, 225, GATE_BOTTOM, 10, "GREY");
        Line rightGate = new Line(1375, GATE_TOP, 1375, GATE_BOTTOM, 10, "GREY");
        arena.addLine(leftGate);
        arena.addLine(rightGate);
    }
    
    private static void createUIElements() {
        topPanel = new Text("Welcome to Air Hockey!", 30, 530, 50, "GREEN", 1);
        Text startText = new Text("Press Enter to start", 25, 650, 100, "GREEN", 1);
        scoreLeft = new Text("0", 80, 100, 470, "RED", 1);
        scoreRight = new Text("0", 80, 1450, 470, "BLUE", 1);
        Text controlsP1 = new Text("Player 1: WASD", 20, 50, 150, "RED", 1);
        Text controlsP2 = new Text("Player 2: Arrow Keys", 20, 1300, 150, "BLUE", 1);
        Text soundControl = new Text("Press 'O' to toggle sound", 18, 10, 780, "GREEN", 1);
        
        arena.addText(topPanel);
        arena.addText(startText);
        arena.addText(scoreLeft);
        arena.addText(scoreRight);
        arena.addText(controlsP1);
        arena.addText(controlsP2);
        arena.addText(soundControl);
    }
    
    private static void gameLoop() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        while (true) {
            handleInput();
            
            if (!gameStarted) {
                waitForGameStart();
                continue;
            }
            
            if (isGameOver()) {
                handleGameOver();
                continue;
            }
            
            updateGame();
            arena.pause();
        }
    }
    
    private static void handleInput() {
        // Sound toggle with debounce
        if (arena.letterPressed('o')) {
            soundEnabled = !soundEnabled;
            // Simple debounce
            for (int i = 0; i < 20; i++) {
                arena.pause();
            }
        }
        
        // Player movement
        updatePlayerPositions();
    }
    
    private static void waitForGameStart() {
        if (arena.enterPressed()) {
            gameStarted = true;
            topPanel.setText("Game On!");
            topPanel.setXPosition(750);
            topPanel.setYPosition(100);
            playSound("drumroll.wav");
        }
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    private static boolean isGameOver() {
        return score1 >= WINNING_SCORE || score2 >= WINNING_SCORE;
    }
    
    private static void handleGameOver() {
        // Stop puck
        puckSpeedX = 0;
        puckSpeedY = 0;
        
        // Reset positions
        resetPositions("center");
        
        // Update UI
        String winner = score1 >= WINNING_SCORE ? "Player 1" : "Player 2";
        String loserScore = score1 >= WINNING_SCORE ? Integer.toString(score2) : Integer.toString(score1);
        
        topPanel.setText(winner + " wins " + WINNING_SCORE + " - " + loserScore + "!");
        topPanel.setXPosition(600);
        topPanel.setYPosition(50);
        
        // Wait for restart
        if (arena.enterPressed()) {
            resetGame();
        }
    }
    
    private static void resetGame() {
        score1 = 0;
        score2 = 0;
        scoreLeft.setText("0");
        scoreRight.setText("0");
        topPanel.setText("Game On!");
        topPanel.setXPosition(750);
        topPanel.setYPosition(100);
        playSound("drumroll.wav");
    }
    
    private static void updateGame() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        // Handle collisions
        handlePlayerCollisions();
        
        // Update puck position
        updatePuckPosition();
        
        // Handle boundary collisions
        handleBoundaryCollisions();
        
        // Check for goals
        checkForGoals();
        
        // Apply friction
        applyFriction();
    }
    
    private static void updatePlayerPositions() {
        // Store previous positions for velocity calculation
        double p1PrevX = player1.getXPosition();
        double p1PrevY = player1.getYPosition();
        double p2PrevX = player2.getXPosition();
        double p2PrevY = player2.getYPosition();
        
        // Player 1 movement (WASD)
        if (arena.letterPressed('w') && player1.getYPosition() > 220) {
            player1.move(0, -MALLET_SPEED);
        }
        if (arena.letterPressed('s') && player1.getYPosition() < 680) {
            player1.move(0, MALLET_SPEED);
        }
        if (arena.letterPressed('a') && player1.getXPosition() > 270) {
            player1.move(-MALLET_SPEED, 0);
        }
        if (arena.letterPressed('d') && player1.getXPosition() < 750) {
            player1.move(MALLET_SPEED, 0);
        }
        
        // Player 2 movement (Arrow keys)
        if (arena.upPressed() && player2.getYPosition() > 220) {
            player2.move(0, -MALLET_SPEED);
        }
        if (arena.downPressed() && player2.getYPosition() < 680) {
            player2.move(0, MALLET_SPEED);
        }
        if (arena.leftPressed() && player2.getXPosition() > 850) {
            player2.move(-MALLET_SPEED, 0);
        }
        if (arena.rightPressed() && player2.getXPosition() < 1330) {
            player2.move(MALLET_SPEED, 0);
        }
    }
    
    private static void handlePlayerCollisions() {
        if (player1.collides(puck)) {
            handleCollision(player1, 0);
            lastHit = 0;
            playSound("hit.wav");
        } else if (player2.collides(puck)) {
            handleCollision(player2, 1);
            lastHit = 1;
            playSound("hit.wav");
        }
    }
    
    private static void handleCollision(Ball player, int playerNum) {
        // Calculate collision response
        double dx = puck.getXPosition() - player.getXPosition();
        double dy = puck.getYPosition() - player.getYPosition();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance == 0) return; // Prevent division by zero
        
        // Normalize collision vector
        dx /= distance;
        dy /= distance;
        
        // Separate overlapping objects
        double overlap = (player.getSize() + puck.getSize()) / 2 - distance;
        if (overlap > 0) {
            puck.setXPosition(puck.getXPosition() + dx * overlap);
            puck.setYPosition(puck.getYPosition() + dy * overlap);
        }
        
        // Calculate relative velocity
        double relativeVelX = puckSpeedX;
        double relativeVelY = puckSpeedY;
        
        // Calculate collision impulse
        double velocityAlongNormal = relativeVelX * dx + relativeVelY * dy;
        
        if (velocityAlongNormal > 0) return; // Objects separating
        
        // Apply collision response
        double restitution = 0.8; // Bounce factor
        double impulse = -(1 + restitution) * velocityAlongNormal;
        
        puckSpeedX += impulse * dx + dx * 3; // Add some extra push
        puckSpeedY += impulse * dy + dy * 3;
        
        // Limit maximum speed
        double speed = Math.sqrt(puckSpeedX * puckSpeedX + puckSpeedY * puckSpeedY);
        if (speed > MAX_SPEED) {
            puckSpeedX = (puckSpeedX / speed) * MAX_SPEED;
            puckSpeedY = (puckSpeedY / speed) * MAX_SPEED;
        }
    }
    
    private static void updatePuckPosition() {
        puck.move(puckSpeedX, puckSpeedY);
    }
    
    private static void handleBoundaryCollisions() {
        double puckX = puck.getXPosition();
        double puckY = puck.getYPosition();
        boolean bounced = false;
        
        // Top and bottom walls
        if (puckY <= TOP_WALL) {
            puckSpeedY = Math.abs(puckSpeedY);
            puck.setYPosition(TOP_WALL);
            bounced = true;
        } else if (puckY >= BOTTOM_WALL) {
            puckSpeedY = -Math.abs(puckSpeedY);
            puck.setYPosition(BOTTOM_WALL);
            bounced = true;
        }
        
        // Left and right walls (excluding goal areas)
        if ((puckY < GATE_TOP || puckY > GATE_BOTTOM)) {
            if (puckX <= LEFT_WALL) {
                puckSpeedX = Math.abs(puckSpeedX);
                puck.setXPosition(LEFT_WALL);
                bounced = true;
            } else if (puckX >= RIGHT_WALL) {
                puckSpeedX = -Math.abs(puckSpeedX);
                puck.setXPosition(RIGHT_WALL);
                bounced = true;
            }
        }
        
        if (bounced) {
            playSound("bounce.wav");
        }
    }
    
    private static void checkForGoals() {
        double puckX = puck.getXPosition();
        double puckY = puck.getYPosition();
        
        // Check for goals
        if (puckY >= GATE_TOP && puckY <= GATE_BOTTOM) {
            if (puckX <= LEFT_GOAL) {
                handleGoal(2); // Player 2 scores
            } else if (puckX >= RIGHT_GOAL) {
                handleGoal(1); // Player 1 scores
            }
        }
    }
    
    private static void handleGoal(int scoringPlayer) {
        playSound("fanfare.wav");
        
        if (scoringPlayer == 1) {
            score1++;
            scoreLeft.setText(Integer.toString(score1));
            topPanel.setText("Player 1 scores!");
        } else {
            score2++;
            scoreRight.setText(Integer.toString(score2));
            topPanel.setText("Player 2 scores!");
        }
        
        topPanel.setXPosition(700);
        
        // Stop puck
        puckSpeedX = 0;
        puckSpeedY = 0;
        
        // Pause for celebration
        for (int i = 0; i < 100; i++) {
            arena.pause();
        }
        
        // Reset positions
        String winner = scoringPlayer == 1 ? "p1" : "p2";
        resetPositions(winner);
        
        topPanel.setText("Game On!");
        topPanel.setXPosition(750);
    }
    
    private static void resetPositions(String winner) {
        // Reset player positions
        player1.setXPosition(400);
        player1.setYPosition(450);
        player2.setXPosition(1200);
        player2.setYPosition(450);
        
        // Reset puck position based on who scored
        puck.setYPosition(450);
        if (winner.equals("p1")) {
            puck.setXPosition(870); // Favor player 1
        } else if (winner.equals("p2")) {
            puck.setXPosition(730); // Favor player 2
        } else {
            puck.setXPosition(800); // Center
        }
    }
    
    private static void applyFriction() {
        puckSpeedX *= FRICTION;
        puckSpeedY *= FRICTION;
        
        // Stop very slow movement
        if (Math.abs(puckSpeedX) < MIN_SPEED) puckSpeedX = 0;
        if (Math.abs(puckSpeedY) < MIN_SPEED) puckSpeedY = 0;
    }
    
    private static void playSound(String filename) {
        if (!soundEnabled) return;
        
        try {
            File file = new File(filename);
            if (file.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
            }
        } catch (Exception e) {
            // Silently fail if sound file not found
        }
    }
}
