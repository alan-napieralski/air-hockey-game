import java.util.*;

/**
 * Particle System Manager
 */
public class ParticleSystem {
    private ArrayList<Particle> particles;
    private Random random;
    
    public ParticleSystem() {
        particles = new ArrayList<>();
        random = new Random();
    }
    
    /**
     * Creates spark particles for collisions
     */
    public void createSparks(double x, double y, double impactVelX, double impactVelY, int count) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 2 + random.nextDouble() * 4;
            double velX = Math.cos(angle) * speed + impactVelX * 0.3;
            double velY = Math.sin(angle) * speed + impactVelY * 0.3;
            double life = 20 + random.nextDouble() * 30;
            double size = 2 + random.nextDouble() * 3;
            
            particles.add(new Particle(x, y, velX, velY, life, "YELLOW", size));
        }
    }
    
    /**
     * Creates trail particles behind puck
     */
    public void createTrail(double x, double y, double velocityX, double velocityY) {
        double speed = Math.sqrt(velocityX * velocityX + velocityY * velocityY);
        if (speed > 3) { // Only create trail if moving fast enough
            double offsetX = -velocityX * 0.5 + (random.nextDouble() - 0.5) * 10;
            double offsetY = -velocityY * 0.5 + (random.nextDouble() - 0.5) * 10;
            double life = 15 + random.nextDouble() * 10;
            double size = 1 + random.nextDouble() * 2;
            
            particles.add(new Particle(x + offsetX, y + offsetY, 0, 0, life, "CYAN", size));
        }
    }
    
    /**
     * Creates goal celebration particles
     */
    public void createCelebration(double x, double y) {
        for (int i = 0; i < 30; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 3 + random.nextDouble() * 6;
            double velX = Math.cos(angle) * speed;
            double velY = Math.sin(angle) * speed - 2; // Slight upward bias
            double life = 40 + random.nextDouble() * 40;
            double size = 3 + random.nextDouble() * 4;
            
            String[] colors = {"RED", "YELLOW", "ORANGE", "WHITE"};
            String color = colors[random.nextInt(colors.length)];
            
            particles.add(new Particle(x, y, velX, velY, life, color, size));
        }
    }
    
    /**
     * Creates power-up pickup effect
     */
    public void createPowerUpEffect(double x, double y, String color) {
        for (int i = 0; i < 15; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 1 + random.nextDouble() * 3;
            double velX = Math.cos(angle) * speed;
            double velY = Math.sin(angle) * speed;
            double life = 30 + random.nextDouble() * 20;
            double size = 2 + random.nextDouble() * 3;
            
            particles.add(new Particle(x, y, velX, velY, life, color, size));
        }
    }
    
    /**
     * Updates all particles and removes dead ones
     */
    public void update() {
        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.update();
            if (!particle.isAlive()) {
                iterator.remove();
            }
        }
    }
    
    /**
     * Renders all particles to the arena
     */
    public void render(GameArena arena) {
        for (Particle particle : particles) {
            Ball particleBall = new Ball(particle.getX(), particle.getY(), 
                                       particle.getSize(), particle.getColor(), 10);
            arena.addBall(particleBall);
        }
    }
    
    /**
     * Gets current particle count for performance monitoring
     */
    public int getParticleCount() {
        return particles.size();
    }
    
    /**
     * Clears all particles (useful for game reset)
     */
    public void clear() {
        particles.clear();
    }
}
