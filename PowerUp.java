import java.util.*;

/**
 * Represents a power-up that can be collected by players
 */
public class PowerUp {
    private double x, y;
    private String type;
    private String color;
    private double size;
    private boolean active;
    private double duration;
    private double spawnTime;
    private Ball visualBall;
    
    // Power-up types
    public static final String SPEED_BOOST = "SPEED_BOOST";
    public static final String BIG_MALLET = "BIG_MALLET";
    public static final String FREEZE = "FREEZE";
    public static final String MAGNETIC = "MAGNETIC";
    
    public PowerUp(double x, double y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.active = true;
        this.spawnTime = System.currentTimeMillis();
        this.duration = getDurationForType(type);
        this.size = 30;
        this.color = getColorForType(type);
        this.visualBall = new Ball(x, y, size, color, 2);
    }
    
    private String getColorForType(String type) {
        switch (type) {
            case SPEED_BOOST: return "GREEN";
            case BIG_MALLET: return "ORANGE";
            case FREEZE: return "CYAN";
            case MAGNETIC: return "MAGENTA";
            default: return "WHITE";
        }
    }
    
    private double getDurationForType(String type) {
        switch (type) {
            case SPEED_BOOST: return 5000; // 5 seconds
            case BIG_MALLET: return 8000; // 8 seconds
            case FREEZE: return 3000; // 3 seconds
            case MAGNETIC: return 6000; // 6 seconds
            default: return 5000;
        }
    }
    
    public boolean checkCollision(Ball player) {
        if (!active) return false;
        
        double dx = player.getXPosition() - x;
        double dy = player.getYPosition() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        return distance < (player.getSize() / 2 + size / 2);
    }
    
    public void collect() {
        active = false;
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() - spawnTime > 15000; // Expire after 15 seconds
    }
    
    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public String getType() { return type; }
    public String getColor() { return color; }
    public double getSize() { return size; }
    public boolean isActive() { return active; }
    public double getDuration() { return duration; }
    public Ball getVisualBall() { return visualBall; }
}

/**
 * Manages active power-ups for a player
 */
class ActivePowerUp {
    private String type;
    private long startTime;
    private double duration;
    private double originalValue; // Store original values for restoration
    
    public ActivePowerUp(String type, double duration) {
        this.type = type;
        this.duration = duration;
        this.startTime = System.currentTimeMillis();
    }
    
    public boolean isExpired() {
        return System.currentTimeMillis() - startTime > duration;
    }
    
    public double getTimeRemaining() {
        return Math.max(0, duration - (System.currentTimeMillis() - startTime));
    }
    
    public String getType() { return type; }
    public void setOriginalValue(double value) { this.originalValue = value; }
    public double getOriginalValue() { return originalValue; }
}

/**
 * Power-Up System Manager
 */
class PowerUpSystem {
    private ArrayList<PowerUp> activePowerUps;
    private HashMap<Integer, ArrayList<ActivePowerUp>> playerEffects; // player -> active effects
    private Random random;
    private long lastSpawnTime;
    private static final long SPAWN_INTERVAL = 8000; // 8 seconds between spawns
    
    public PowerUpSystem() {
        activePowerUps = new ArrayList<>();
        playerEffects = new HashMap<>();
        playerEffects.put(1, new ArrayList<>());
        playerEffects.put(2, new ArrayList<>());
        random = new Random();
        lastSpawnTime = System.currentTimeMillis();
    }
    
    /**
     * Spawns a random power-up at a random location
     */
    public void spawnRandomPowerUp() {
        if (System.currentTimeMillis() - lastSpawnTime < SPAWN_INTERVAL) {
            return;
        }
        
        if (activePowerUps.size() >= 2) { // Max 2 power-ups at once
            return;
        }
        
        // Random position in middle area
        double x = 600 + random.nextDouble() * 400;
        double y = 300 + random.nextDouble() * 200;
        
        // Random power-up type
        String[] types = {
            PowerUp.SPEED_BOOST, 
            PowerUp.BIG_MALLET, 
            PowerUp.FREEZE, 
            PowerUp.MAGNETIC
        };
        String type = types[random.nextInt(types.length)];
        
        activePowerUps.add(new PowerUp(x, y, type));
        lastSpawnTime = System.currentTimeMillis();
    }
    
    /**
     * Checks for power-up collisions with players
     */
    public PowerUp checkCollisions(Ball player1, Ball player2) {
        Iterator<PowerUp> iterator = activePowerUps.iterator();
        while (iterator.hasNext()) {
            PowerUp powerUp = iterator.next();
            
            if (powerUp.checkCollision(player1)) {
                iterator.remove();
                return powerUp;
            } else if (powerUp.checkCollision(player2)) {
                iterator.remove();
                return powerUp;
            }
            
            // Remove expired power-ups
            if (powerUp.isExpired()) {
                iterator.remove();
            }
        }
        return null;
    }
    
    /**
     * Applies a power-up effect to a player
     */
    public void applyPowerUp(int playerId, String powerUpType) {
        ActivePowerUp effect = null;
        
        switch (powerUpType) {
            case PowerUp.SPEED_BOOST:
                effect = new ActivePowerUp(powerUpType, 5000);
                break;
            case PowerUp.BIG_MALLET:
                effect = new ActivePowerUp(powerUpType, 8000);
                break;
            case PowerUp.FREEZE:
                // Apply to opponent instead
                int opponentId = playerId == 1 ? 2 : 1;
                effect = new ActivePowerUp(powerUpType, 3000);
                playerEffects.get(opponentId).add(effect);
                return;
            case PowerUp.MAGNETIC:
                effect = new ActivePowerUp(powerUpType, 6000);
                break;
        }
        
        if (effect != null) {
            playerEffects.get(playerId).add(effect);
        }
    }
    
    /**
     * Updates all active effects and removes expired ones
     */
    public void updateEffects() {
        for (ArrayList<ActivePowerUp> effects : playerEffects.values()) {
            Iterator<ActivePowerUp> iterator = effects.iterator();
            while (iterator.hasNext()) {
                ActivePowerUp effect = iterator.next();
                if (effect.isExpired()) {
                    iterator.remove();
                }
            }
        }
    }
    
    /**
     * Checks if a player has a specific effect active
     */
    public boolean hasEffect(int playerId, String effectType) {
        for (ActivePowerUp effect : playerEffects.get(playerId)) {
            if (effect.getType().equals(effectType)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Gets the modified speed for a player based on active effects
     */
    public double getModifiedSpeed(int playerId, double baseSpeed) {
        double speed = baseSpeed;
        
        if (hasEffect(playerId, PowerUp.SPEED_BOOST)) {
            speed *= 1.5; // 50% speed boost
        }
        if (hasEffect(playerId, PowerUp.FREEZE)) {
            speed *= 0.1; // Nearly frozen
        }
        
        return speed;
    }
    
    /**
     * Gets the modified mallet size for a player
     */
    public double getModifiedMalletSize(int playerId, double baseSize) {
        if (hasEffect(playerId, PowerUp.BIG_MALLET)) {
            return baseSize * 1.4; // 40% bigger mallet
        }
        return baseSize;
    }
    
    /**
     * Applies magnetic effect to puck if player has magnetic power-up
     */
    public void applyMagneticEffect(int playerId, Ball player, Ball puck, double[] puckVelocity) {
        if (!hasEffect(playerId, PowerUp.MAGNETIC)) return;
        
        double dx = player.getXPosition() - puck.getXPosition();
        double dy = player.getYPosition() - puck.getYPosition();
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < 150) { // Magnetic range
            double force = 0.3;
            double normalizedDx = dx / distance;
            double normalizedDy = dy / distance;
            
            puckVelocity[0] += normalizedDx * force;
            puckVelocity[1] += normalizedDy * force;
        }
    }
    
    /**
     * Gets all active power-ups for rendering
     */
    public ArrayList<PowerUp> getActivePowerUps() {
        return activePowerUps;
    }
    
    /**
     * Gets active effects for a player (for UI display)
     */
    public ArrayList<ActivePowerUp> getPlayerEffects(int playerId) {
        return playerEffects.get(playerId);
    }
    
    /**
     * Clears all power-ups and effects
     */
    public void reset() {
        activePowerUps.clear();
        for (ArrayList<ActivePowerUp> effects : playerEffects.values()) {
            effects.clear();
        }
        lastSpawnTime = System.currentTimeMillis();
    }
}
