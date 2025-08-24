/**
 * Utility class for game mechanics and helper functions
 * This class has been simplified and improved for better maintainability
 */
public class GameLoop {
    
    // Constants for boundaries
    private static final int PLAYER_SPEED = 12;
    private static final double P1_LEFT_BOUNDARY = 270;
    private static final double P1_RIGHT_BOUNDARY = 750;
    private static final double P2_LEFT_BOUNDARY = 850;
    private static final double P2_RIGHT_BOUNDARY = 1330;
    private static final double TOP_BOUNDARY = 220;
    private static final double BOTTOM_BOUNDARY = 680;
    
    /**
     * Handles player movement with proper boundary checking
     * @param playerNum Player identifier ("p1" or "p2")
     * @param player The Ball object representing the player
     * @param arena The GameArena for input detection
     */
    public static void handlePlayerMovement(String playerNum, Ball player, GameArena arena) {
        if (playerNum.equals("p1")) {
            handlePlayer1Movement(player, arena);
        } else if (playerNum.equals("p2")) {
            handlePlayer2Movement(player, arena);
        }
    }
    
    private static void handlePlayer1Movement(Ball player, GameArena arena) {
        double currentX = player.getXPosition();
        double currentY = player.getYPosition();
        
        // Vertical movement
        if (arena.letterPressed('w') && currentY > TOP_BOUNDARY) {
            player.move(0, -PLAYER_SPEED);
        }
        if (arena.letterPressed('s') && currentY < BOTTOM_BOUNDARY) {
            player.move(0, PLAYER_SPEED);
        }
        
        // Horizontal movement (restricted to left half)
        if (arena.letterPressed('a') && currentX > P1_LEFT_BOUNDARY) {
            player.move(-PLAYER_SPEED, 0);
        }
        if (arena.letterPressed('d') && currentX < P1_RIGHT_BOUNDARY) {
            player.move(PLAYER_SPEED, 0);
        }
    }
    
    private static void handlePlayer2Movement(Ball player, GameArena arena) {
        double currentX = player.getXPosition();
        double currentY = player.getYPosition();
        
        // Vertical movement
        if (arena.upPressed() && currentY > TOP_BOUNDARY) {
            player.move(0, -PLAYER_SPEED);
        }
        if (arena.downPressed() && currentY < BOTTOM_BOUNDARY) {
            player.move(0, PLAYER_SPEED);
        }
        
        // Horizontal movement (restricted to right half)
        if (arena.leftPressed() && currentX > P2_LEFT_BOUNDARY) {
            player.move(-PLAYER_SPEED, 0);
        }
        if (arena.rightPressed() && currentX < P2_RIGHT_BOUNDARY) {
            player.move(PLAYER_SPEED, 0);
        }
    }
    
    /**
     * Resets game objects to starting positions
     * @param p1 Player 1 ball
     * @param p2 Player 2 ball
     * @param puck The puck ball
     * @param advantage Who gets the advantage ("p1", "p2", or "center")
     */
    public static void resetPositions(Ball p1, Ball p2, Ball puck, String advantage) {
        // Reset player positions to starting locations
        p1.setXPosition(400);
        p1.setYPosition(450);
        p2.setXPosition(1200);
        p2.setYPosition(450);
        
        // Reset puck position
        puck.setYPosition(450);
        
        switch (advantage.toLowerCase()) {
            case "p1":
                puck.setXPosition(870); // Slightly favors player 1
                break;
            case "p2":
                puck.setXPosition(730); // Slightly favors player 2
                break;
            default:
                puck.setXPosition(800); // Center position
                break;
        }
    }
    
    /**
     * Calculates the distance between two balls
     * @param ball1 First ball
     * @param ball2 Second ball
     * @return Distance between the centers of the balls
     */
    public static double calculateDistance(Ball ball1, Ball ball2) {
        double dx = ball1.getXPosition() - ball2.getXPosition();
        double dy = ball1.getYPosition() - ball2.getYPosition();
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    /**
     * Normalizes a 2D vector
     * @param x X component
     * @param y Y component
     * @return Normalized vector as [x, y]
     */
    public static double[] normalizeVector(double x, double y) {
        double magnitude = Math.sqrt(x * x + y * y);
        if (magnitude == 0) {
            return new double[]{0, 0};
        }
        return new double[]{x / magnitude, y / magnitude};
    }
    
    /**
     * Clamps a value between minimum and maximum bounds
     * @param value Value to clamp
     * @param min Minimum bound
     * @param max Maximum bound
     * @return Clamped value
     */
    public static double clamp(double value, double min, double max) {
        return Math.min(Math.max(value, min), max);
    }
    
    /**
     * Checks if a point is within the goal area
     * @param x X coordinate
     * @param y Y coordinate
     * @param isLeftGoal True for left goal, false for right goal
     * @return True if point is in goal area
     */
    public static boolean isInGoalArea(double x, double y, boolean isLeftGoal) {
        boolean inGoalHeight = y >= 310 && y <= 590;
        
        if (isLeftGoal) {
            return inGoalHeight && x <= 140;
        } else {
            return inGoalHeight && x >= 1460;
        }
    }
}
