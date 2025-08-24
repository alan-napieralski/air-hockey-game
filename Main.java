import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;
import java.util.*;

public class Main {
    // Game constants
    private static final int ARENA_WIDTH = 1600;
    private static final int ARENA_HEIGHT = 800;
    private static final int WINNING_SCORE = 6;
    private static final double FRICTION = 0.998;
    private static final int BASE_MALLET_SPEED = 12;
    private static final double MIN_SPEED = 0.1;
    private static final double MAX_SPEED = 20.0;
    private static final double SPIN_FACTOR = 0.3;
    
    // Boundary constants
    private static final double LEFT_WALL = 250;
    private static final double RIGHT_WALL = 1350;
    private static final double TOP_WALL = 200;
    private static final double BOTTOM_WALL = 700;
    private static final double GATE_TOP = 310;
    private static final double GATE_BOTTOM = 590;
    private static final double LEFT_GOAL = 140;
    private static final double RIGHT_GOAL = 1460;
    
    // Game objects
    private static GameArena arena;
    private static Ball player1, player2, puck;
    private static Text topPanel, scoreLeft, scoreRight, gameMode, aiStatus;
    private static ArrayList<Text> uiElements = new ArrayList<>();
    
    // Game state
    private static int score1 = 0, score2 = 0;
    private static double puckSpeedX = 0.0, puckSpeedY = 0.0;
    private static double puckSpinX = 0.0, puckSpinY = 0.0; // Spin mechanics
    private static int lastHit = 0;
    private static boolean soundEnabled = true;
    private static boolean gameStarted = false;
    private static String currentGameMode = "MULTIPLAYER"; // MULTIPLAYER, SINGLE_PLAYER
    
    // Enhanced systems
    private static ParticleSystem particles;
    private static PowerUpSystem powerUps;
    private static AIPlayer aiPlayer;
    private static ScreenShake screenShake;
    
    // Settings
    private static HashMap<String, Integer> keyBindings;
    private static boolean showSettings = false;
    private static double masterVolume = 1.0;
    
    public static void main(String[] args) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        initializeGame();
        gameLoop();
    }
    
    private static void initializeGame() {
        arena = new GameArena(ARENA_WIDTH, ARENA_HEIGHT);
        
        // Initialize enhanced systems
        particles = new ParticleSystem();
        powerUps = new PowerUpSystem();
        screenShake = new ScreenShake();
        
        // Initialize key bindings
        initializeKeyBindings();
        
        // Create arena elements
        createArenaElements();
        
        // Create players and puck
        player1 = new Ball(400, 450, 100, "RED", 1);
        player2 = new Ball(1200, 450, 100, "BLUE", 1);
        puck = new Ball(800, 450, 40, "BLACK", 1);
        
        arena.addBall(player1);
        arena.addBall(player2);
        arena.addBall(puck);
        
        // Initialize AI (default medium difficulty)
        aiPlayer = new AIPlayer(player2, 2);
        
        // Create UI elements
        createUIElements();
    }
    
    private static void initializeKeyBindings() {
        keyBindings = new HashMap<>();
        // Player 1 default controls
        keyBindings.put("P1_UP", KeyEvent.VK_W);
        keyBindings.put("P1_DOWN", KeyEvent.VK_S);
        keyBindings.put("P1_LEFT", KeyEvent.VK_A);
        keyBindings.put("P1_RIGHT", KeyEvent.VK_D);
        
        // System controls
        keyBindings.put("SETTINGS", KeyEvent.VK_ESCAPE);
        keyBindings.put("SOUND_TOGGLE", KeyEvent.VK_O);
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
        topPanel = new Text("Enhanced Air Hockey!", 30, 650, 50, "GREEN", 1);
        Text startText = new Text("Press ENTER to start | ESC for settings", 20, 550, 100, "GREEN", 1);
        scoreLeft = new Text("0", 80, 100, 470, "RED", 1);
        scoreRight = new Text("0", 80, 1450, 470, "BLUE", 1);
        
        gameMode = new Text("Mode: Multiplayer", 18, 50, 130, "WHITE", 1);
        aiStatus = new Text("", 16, 50, 150, "YELLOW", 1);
        
        Text controls1 = new Text("P1: WASD", 16, 50, 180, "RED", 1);
        Text controls2 = new Text("P2: Arrows", 16, 50, 200, "BLUE", 1);
        Text powerUpInfo = new Text("Collect power-ups for special abilities!", 16, 500, 130, "MAGENTA", 1);
        Text soundControl = new Text("O: Toggle Sound | ESC: Settings", 16, 10, 780, "GREEN", 1);
        
        arena.addText(topPanel);
        arena.addText(startText);
        arena.addText(scoreLeft);
        arena.addText(scoreRight);
        arena.addText(gameMode);
        arena.addText(aiStatus);
        arena.addText(controls1);
        arena.addText(controls2);
        arena.addText(powerUpInfo);
        arena.addText(soundControl);
        
        // Store UI elements for management
        uiElements.add(startText);
        uiElements.add(controls1);
        uiElements.add(controls2);
        uiElements.add(powerUpInfo);
        uiElements.add(soundControl);
    }
    
    private static void gameLoop() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        while (true) {
            handleInput();
            
            if (showSettings) {
                displaySettings();
                arena.pause();
                continue;
            }
            
            if (!gameStarted) {
                waitForGameStart();
                continue;
            }
            
            if (isGameOver()) {
                handleGameOver();
                continue;
            }
            
            updateGame();
            renderGame();
            arena.pause();
        }
    }
    
    private static void handleInput() {
        // Settings toggle
        if (arena.escPressed()) {
            showSettings = !showSettings;
            for (int i = 0; i < 20; i++) arena.pause(); // Debounce
        }
        
        // Sound toggle
        if (arena.letterPressed('o')) {
            soundEnabled = !soundEnabled;
            for (int i = 0; i < 20; i++) arena.pause();
        }
        
        // Game mode toggle (only in menu)
        if (!gameStarted && arena.letterPressed('m')) {
            currentGameMode = currentGameMode.equals("MULTIPLAYER") ? "SINGLE_PLAYER" : "MULTIPLAYER";
            updateGameModeDisplay();
            for (int i = 0; i < 20; i++) arena.pause();
        }
        
        // AI difficulty adjustment (single player mode)
        if (currentGameMode.equals("SINGLE_PLAYER") && !gameStarted) {
            if (arena.letterPressed('1')) aiPlayer.setDifficulty(1);
            if (arena.letterPressed('2')) aiPlayer.setDifficulty(2);
            if (arena.letterPressed('3')) aiPlayer.setDifficulty(3);
        }
        
        // Player movement
        if (gameStarted) {
            updatePlayerPositions();
        }
    }
    
    private static void displaySettings() {
        // Simple settings display - in a full implementation, this would be a proper menu
        topPanel.setText("Settings Menu - ESC to close");
        topPanel.setXPosition(650);
    }
    
    private static void updateGameModeDisplay() {
        gameMode.setText("Mode: " + (currentGameMode.equals("MULTIPLAYER") ? "Multiplayer" : "vs AI"));
        if (currentGameMode.equals("SINGLE_PLAYER")) {
            aiStatus.setText("AI Difficulty: " + getDifficultyName(aiPlayer.getDifficulty()) + " (1/2/3 to change)");
        } else {
            aiStatus.setText("");
        }
    }
    
    private static String getDifficultyName(int difficulty) {
        switch (difficulty) {
            case 1: return "Easy";
            case 2: return "Medium";
            case 3: return "Hard";
            default: return "Medium";
        }
    }
    
    private static void waitForGameStart() {
        if (arena.enterPressed()) {
            gameStarted = true;
            hideMenuUI();
            topPanel.setText("Game On!");
            topPanel.setXPosition(750);
            topPanel.setYPosition(100);
            playSound("drumroll.wav");
            
            // Reset game systems
            particles.clear();
            powerUps.reset();
            if (currentGameMode.equals("SINGLE_PLAYER")) {
                aiPlayer.reset();
            }
        }
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    private static void hideMenuUI() {
        for (Text element : uiElements) {
            element.setText("");
        }
    }
    
    private static boolean isGameOver() {
        return score1 >= WINNING_SCORE || score2 >= WINNING_SCORE;
    }
    
    private static void handleGameOver() {
        puckSpeedX = 0;
        puckSpeedY = 0;
        resetPositions("center");
        
        String winner = score1 >= WINNING_SCORE ? "Player 1" : 
                       (currentGameMode.equals("SINGLE_PLAYER") ? "AI" : "Player 2");
        String loserScore = score1 >= WINNING_SCORE ? Integer.toString(score2) : Integer.toString(score1);
        
        topPanel.setText(winner + " wins " + WINNING_SCORE + " - " + loserScore + "!");
        topPanel.setXPosition(600);
        topPanel.setYPosition(50);
        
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
        particles.clear();
        powerUps.reset();
        if (currentGameMode.equals("SINGLE_PLAYER")) {
            aiPlayer.reset();
        }
        playSound("drumroll.wav");
    }
    
    private static void updateGame() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        // Update enhanced systems
        particles.update();
        powerUps.spawnRandomPowerUp();
        powerUps.updateEffects();
        screenShake.update();
        
        // AI update for single player
        if (currentGameMode.equals("SINGLE_PLAYER")) {
            aiPlayer.update(puck, player1, puckSpeedX, puckSpeedY);
        }
        
        // Handle power-up collisions
        handlePowerUpCollisions();
        
        // Handle player-puck collisions
        handlePlayerCollisions();
        
        // Update puck physics
        updatePuckPhysics();
        
        // Handle boundary collisions
        handleBoundaryCollisions();
        
        // Check for goals
        checkForGoals();
        
        // Apply friction and spin
        applyPhysics();
    }
    
    private static void updatePlayerPositions() {
        double speed1 = powerUps.getModifiedSpeed(1, BASE_MALLET_SPEED);
        double speed2 = currentGameMode.equals("SINGLE_PLAYER") ? 0 : 
                       powerUps.getModifiedSpeed(2, BASE_MALLET_SPEED);
        
        // Player 1 movement (WASD)
        if (arena.letterPressed('w') && player1.getYPosition() > 220) {
            player1.move(0, -speed1);
        }
        if (arena.letterPressed('s') && player1.getYPosition() < 680) {
            player1.move(0, speed1);
        }
        if (arena.letterPressed('a') && player1.getXPosition() > 270) {
            player1.move(-speed1, 0);
        }
        if (arena.letterPressed('d') && player1.getXPosition() < 750) {
            player1.move(speed1, 0);
        }
        
        // Player 2 movement (only in multiplayer)
        if (currentGameMode.equals("MULTIPLAYER")) {
            if (arena.upPressed() && player2.getYPosition() > 220) {
                player2.move(0, -speed2);
            }
            if (arena.downPressed() && player2.getYPosition() < 680) {
                player2.move(0, speed2);
            }
            if (arena.leftPressed() && player2.getXPosition() > 850) {
                player2.move(-speed2, 0);
            }
            if (arena.rightPressed() && player2.getXPosition() < 1330) {
                player2.move(speed2, 0);
            }
        }
        
        // Update mallet sizes based on power-ups
        player1.setSize(powerUps.getModifiedMalletSize(1, 100));
        player2.setSize(powerUps.getModifiedMalletSize(2, 100));
    }
    
    private static void handlePowerUpCollisions() {
        PowerUp collectedPowerUp = powerUps.checkCollisions(player1, player2);
        if (collectedPowerUp != null) {
            // Determine which player collected it
            int playerId = collectedPowerUp.checkCollision(player1) ? 1 : 2;
            
            // Apply power-up effect
            powerUps.applyPowerUp(playerId, collectedPowerUp.getType());
            
            // Create visual effect
            particles.createPowerUpEffect(collectedPowerUp.getX(), collectedPowerUp.getY(), 
                                        collectedPowerUp.getColor());
            
            // Play sound
            playSound("powerup.wav");
        }
    }
    
    private static void handlePlayerCollisions() {
        if (player1.collides(puck)) {
            handleAdvancedCollision(player1, 1);
            lastHit = 0;
        } else if (player2.collides(puck)) {
            handleAdvancedCollision(player2, 2);
            lastHit = 1;
        }
    }
    
    private static void handleAdvancedCollision(Ball player, int playerNum) {
        // Calculate collision response with spin
        double dx = puck.getXPosition() - player.getXPosition();
        double dy = puck.getYPosition() - player.getYPosition();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance == 0) return;
        
        // Normalize collision vector
        dx /= distance;
        dy /= distance;
        
        // Separate overlapping objects
        double overlap = (player.getSize() + puck.getSize()) / 2 - distance;
        if (overlap > 0) {
            puck.setXPosition(puck.getXPosition() + dx * overlap);
            puck.setYPosition(puck.getYPosition() + dy * overlap);
        }
        
        // Calculate impact velocity
        double impactSpeed = Math.sqrt(puckSpeedX * puckSpeedX + puckSpeedY * puckSpeedY);
        
        // Apply collision with enhanced physics
        double restitution = 0.85;
        double velocityAlongNormal = puckSpeedX * dx + puckSpeedY * dy;
        
        if (velocityAlongNormal > 0) return;
        
        double impulse = -(1 + restitution) * velocityAlongNormal;
        double pushForce = 4.0; // Base push force
        
        // Apply power-up modifications
        if (powerUps.hasEffect(playerNum, PowerUp.SPEED_BOOST)) {
            pushForce *= 1.3;
        }
        
        puckSpeedX += impulse * dx + dx * pushForce;
        puckSpeedY += impulse * dy + dy * pushForce;
        
        // Add spin based on collision angle
        double tangentX = -dy;
        double tangentY = dx;
        double tangentialVelocity = puckSpeedX * tangentX + puckSpeedY * tangentY;
        
        puckSpinX += tangentialVelocity * SPIN_FACTOR * tangentX;
        puckSpinY += tangentialVelocity * SPIN_FACTOR * tangentY;
        
        // Limit maximum speed
        double speed = Math.sqrt(puckSpeedX * puckSpeedX + puckSpeedY * puckSpeedY);
        if (speed > MAX_SPEED) {
            puckSpeedX = (puckSpeedX / speed) * MAX_SPEED;
            puckSpeedY = (puckSpeedY / speed) * MAX_SPEED;
        }
        
        // Create particle effects
        particles.createSparks(puck.getXPosition(), puck.getYPosition(), 
                              puckSpeedX, puckSpeedY, (int)(impactSpeed / 2));
        
        // Screen shake on hard hits
        if (impactSpeed > 8) {
            screenShake.shake(5, 200);
        }
        
        playSound("hit.wav");
    }
    
    private static void updatePuckPhysics() {
        // Apply magnetic effects
        double[] puckVel = {puckSpeedX, puckSpeedY};
        powerUps.applyMagneticEffect(1, player1, puck, puckVel);
        powerUps.applyMagneticEffect(2, player2, puck, puckVel);
        puckSpeedX = puckVel[0];
        puckSpeedY = puckVel[1];
        
        // Apply spin to movement
        puckSpeedX += puckSpinX * 0.1;
        puckSpeedY += puckSpinY * 0.1;
        
        // Update position
        puck.move(puckSpeedX, puckSpeedY);
        
        // Create trail particles for fast-moving puck
        particles.createTrail(puck.getXPosition(), puck.getYPosition(), puckSpeedX, puckSpeedY);
    }
    
    private static void handleBoundaryCollisions() {
        double puckX = puck.getXPosition();
        double puckY = puck.getYPosition();
        boolean bounced = false;
        
        // Top and bottom walls
        if (puckY <= TOP_WALL) {
            puckSpeedY = Math.abs(puckSpeedY) * 0.9; // Some energy loss
            puckSpinY *= -0.8; // Reverse and reduce spin
            puck.setYPosition(TOP_WALL);
            bounced = true;
        } else if (puckY >= BOTTOM_WALL) {
            puckSpeedY = -Math.abs(puckSpeedY) * 0.9;
            puckSpinY *= -0.8;
            puck.setYPosition(BOTTOM_WALL);
            bounced = true;
        }
        
        // Left and right walls (excluding goal areas)
        if ((puckY < GATE_TOP || puckY > GATE_BOTTOM)) {
            if (puckX <= LEFT_WALL) {
                puckSpeedX = Math.abs(puckSpeedX) * 0.9;
                puckSpinX *= -0.8;
                puck.setXPosition(LEFT_WALL);
                bounced = true;
            } else if (puckX >= RIGHT_WALL) {
                puckSpeedX = -Math.abs(puckSpeedX) * 0.9;
                puckSpinX *= -0.8;
                puck.setXPosition(RIGHT_WALL);
                bounced = true;
            }
        }
        
        if (bounced) {
            particles.createSparks(puck.getXPosition(), puck.getYPosition(), 
                                 puckSpeedX, puckSpeedY, 3);
            playSound("bounce.wav");
        }
    }
    
    private static void checkForGoals() {
        double puckX = puck.getXPosition();
        double puckY = puck.getYPosition();
        
        if (puckY >= GATE_TOP && puckY <= GATE_BOTTOM) {
            if (puckX <= LEFT_GOAL) {
                handleGoal(2);
            } else if (puckX >= RIGHT_GOAL) {
                handleGoal(1);
            }
        }
    }
    
    private static void handleGoal(int scoringPlayer) {
        playSound("fanfare.wav");
        
        // Create celebration particles
        double goalX = scoringPlayer == 1 ? RIGHT_GOAL : LEFT_GOAL;
        particles.createCelebration(goalX, 450);
        
        // Screen shake for goal
        screenShake.shake(10, 500);
        
        if (scoringPlayer == 1) {
            score1++;
            scoreLeft.setText(Integer.toString(score1));
            topPanel.setText("Player 1 scores!");
        } else {
            score2++;
            scoreRight.setText(Integer.toString(score2));
            String scorerName = currentGameMode.equals("SINGLE_PLAYER") ? "AI" : "Player 2";
            topPanel.setText(scorerName + " scores!");
        }
        
        topPanel.setXPosition(700);
        
        // Stop puck
        puckSpeedX = 0;
        puckSpeedY = 0;
        puckSpinX = 0;
        puckSpinY = 0;
        
        // Pause for celebration
        for (int i = 0; i < 120; i++) {
            particles.update();
            renderGame();
            arena.pause();
        }
        
        // Reset positions
        String winner = scoringPlayer == 1 ? "p1" : "p2";
        resetPositions(winner);
        
        topPanel.setText("Game On!");
        topPanel.setXPosition(750);
    }
    
    private static void resetPositions(String winner) {
        player1.setXPosition(400);
        player1.setYPosition(450);
        player2.setXPosition(1200);
        player2.setYPosition(450);
        
        puck.setYPosition(450);
        if (winner.equals("p1")) {
            puck.setXPosition(870);
        } else if (winner.equals("p2")) {
            puck.setXPosition(730);
        } else {
            puck.setXPosition(800);
        }
    }
    
    private static void applyPhysics() {
        // Apply friction
        puckSpeedX *= FRICTION;
        puckSpeedY *= FRICTION;
        puckSpinX *= 0.99; // Spin decays faster than linear motion
        puckSpinY *= 0.99;
        
        // Stop very slow movement
        if (Math.abs(puckSpeedX) < MIN_SPEED) puckSpeedX = 0;
        if (Math.abs(puckSpeedY) < MIN_SPEED) puckSpeedY = 0;
        if (Math.abs(puckSpinX) < 0.01) puckSpinX = 0;
        if (Math.abs(puckSpinY) < 0.01) puckSpinY = 0;
    }
    
    private static void renderGame() {
        // Clear previous frame particles
        arena.clearGameArena();
        
        // Re-add static elements
        createArenaElements();
        
        // Add game objects
        arena.addBall(player1);
        arena.addBall(player2);
        arena.addBall(puck);
        
        // Render power-ups
        for (PowerUp powerUp : powerUps.getActivePowerUps()) {
            arena.addBall(powerUp.getVisualBall());
        }
        
        // Render particles
        particles.render(arena);
        
        // Re-add UI elements
        arena.addText(topPanel);
        arena.addText(scoreLeft);
        arena.addText(scoreRight);
        arena.addText(gameMode);
        arena.addText(aiStatus);
        
        // Add power-up status indicators
        renderPowerUpStatus();
    }
    
    private static void renderPowerUpStatus() {
        // Display active power-ups for each player
        ArrayList<ActivePowerUp> p1Effects = powerUps.getPlayerEffects(1);
        ArrayList<ActivePowerUp> p2Effects = powerUps.getPlayerEffects(2);
        
        int yOffset = 0;
        for (ActivePowerUp effect : p1Effects) {
            String text = "P1: " + effect.getType() + " (" + (int)(effect.getTimeRemaining()/1000) + "s)";
            Text statusText = new Text(text, 14, 50, 250 + yOffset, "GREEN", 1);
            arena.addText(statusText);
            yOffset += 20;
        }
        
        yOffset = 0;
        for (ActivePowerUp effect : p2Effects) {
            String playerName = currentGameMode.equals("SINGLE_PLAYER") ? "AI" : "P2";
            String text = playerName + ": " + effect.getType() + " (" + (int)(effect.getTimeRemaining()/1000) + "s)";
            Text statusText = new Text(text, 14, 1300, 250 + yOffset, "GREEN", 1);
            arena.addText(statusText);
            yOffset += 20;
        }
    }
    
    private static void playSound(String filename) {
        if (!soundEnabled) return;
        
        try {
            File file = new File(filename);
            if (file.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                
                // Apply volume
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    float gain = (float) (Math.log(masterVolume) / Math.log(10.0) * 20.0);
                    gainControl.setValue(gain);
                }
                
                clip.start();
            }
        } catch (Exception e) {
            // Silently handle missing audio files
        }
    }
}

/**
 * Simple screen shake effect
 */
class ScreenShake {
    private int intensity;
    private long duration;
    private long startTime;
    private boolean active;
    
    public void shake(int intensity, long duration) {
        this.intensity = intensity;
        this.duration = duration;
        this.startTime = System.currentTimeMillis();
        this.active = true;
    }
    
    public void update() {
        if (active && System.currentTimeMillis() - startTime > duration) {
            active = false;
        }
    }
    
    public boolean isActive() {
        return active;
    }
    
    public int getCurrentIntensity() {
        if (!active) return 0;
        
        double progress = (double)(System.currentTimeMillis() - startTime) / duration;
        return (int)(intensity * (1.0 - progress));
    }
}
