/**
 * Manages active power-ups for a player
 */
public class ActivePowerUp {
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
