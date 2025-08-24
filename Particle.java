import java.util.*;

/**
 * Particle class for visual effects
 */
public class Particle {
    private double x, y;
    private double velocityX, velocityY;
    private double life;
    private double maxLife;
    private String color;
    private double size;
    private double gravity;
    private double fadeRate;
    
    public Particle(double x, double y, double velocityX, double velocityY, 
                   double life, String color, double size) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.size = size;
        this.gravity = 0.1;
        this.fadeRate = 1.0;
    }
    
    public void update() {
        // Update position
        x += velocityX;
        y += velocityY;
        
        // Apply gravity
        velocityY += gravity;
        
        // Apply air resistance
        velocityX *= 0.98;
        velocityY *= 0.98;
        
        // Decrease life
        life -= fadeRate;
    }
    
    public boolean isAlive() {
        return life > 0;
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public String getColor() { return color; }
    public double getSize() { return size * (life / maxLife); } // Size fades with life
    public double getAlpha() { return life / maxLife; } // For transparency effect
}
