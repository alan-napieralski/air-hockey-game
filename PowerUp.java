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
