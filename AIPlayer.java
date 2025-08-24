/**
 * AI Player with different difficulty levels and strategies
 */
public class AIPlayer {
    private Ball aiMallet;
    private int difficulty; // 1 = Easy, 2 = Medium, 3 = Hard
    private double reactionTime;
    private double accuracy;
    private double speed;
    private String strategy;
    private long lastDecisionTime;
    private double targetX, targetY;
    private boolean isDefending;
    
    // AI Constants
    private static final double DEFENSE_LINE = 1100; // X position to start defending
    private static final double GOAL_CENTER_Y = 450;
    private static final double ATTACK_THRESHOLD = 200; // Distance to start attacking
    
    public AIPlayer(Ball mallet, int difficulty) {
        this.aiMallet = mallet;
        this.difficulty = difficulty;
        this.lastDecisionTime = 0;
        this.isDefending = true;
        
        setupDifficultyParameters();
    }
    
    private void setupDifficultyParameters() {
        switch (difficulty) {
            case 1: // Easy
                reactionTime = 300; // 300ms delay
                accuracy = 0.6; // 60% accuracy
                speed = 0.7; // 70% of max speed
                strategy = "DEFENSIVE";
                break;
            case 2: // Medium
                reactionTime = 200; // 200ms delay
                accuracy = 0.8; // 80% accuracy
                speed = 0.85; // 85% of max speed
                strategy = "BALANCED";
                break;
            case 3: // Hard
                reactionTime = 100; // 100ms delay
                accuracy = 0.95; // 95% accuracy
                speed = 1.0; // Full speed
                strategy = "AGGRESSIVE";
                break;
        }
    }
    
    /**
     * Main AI update method - decides what the AI should do
     */
    public void update(Ball puck, Ball humanPlayer, double puckVelX, double puckVelY) {
        long currentTime = System.currentTimeMillis();
        
        // AI reaction time simulation
        if (currentTime - lastDecisionTime < reactionTime) {
            executeCurrentDecision();
            return;
        }
        
        makeDecision(puck, humanPlayer, puckVelX, puckVelY);
        lastDecisionTime = currentTime;
    }
    
    private void makeDecision(Ball puck, Ball humanPlayer, double puckVelX, double puckVelY) {
        double puckX = puck.getXPosition();
        double puckY = puck.getYPosition();
        double aiX = aiMallet.getXPosition();
        double aiY = aiMallet.getYPosition();
        
        // Predict where puck will be
        double[] predictedPos = predictPuckPosition(puckX, puckY, puckVelX, puckVelY, 30);
        
        // Determine strategy based on game situation
        determineStrategy(puckX, puckY, puckVelX, puckVelY, humanPlayer);
        
        // Choose target based on strategy
        chooseTarget(predictedPos, puckX, puckY, humanPlayer);
    }
    
    private void determineStrategy(double puckX, double puckY, double velX, double velY, Ball humanPlayer) {
        // Is puck coming towards AI's goal?
        boolean puckComingToGoal = velX > 0 && puckX > 800;
        
        // Is puck in AI's territory?
        boolean puckInTerritory = puckX > DEFENSE_LINE;
        
        // Distance to goal
        double distanceToGoal = Math.abs(puckY - GOAL_CENTER_Y);
        
        if (strategy.equals("AGGRESSIVE")) {
            isDefending = puckComingToGoal && distanceToGoal < 100;
        } else if (strategy.equals("DEFENSIVE")) {
            isDefending = puckInTerritory || puckComingToGoal;
        } else { // BALANCED
            isDefending = (puckComingToGoal && distanceToGoal < 150) || 
                         (puckInTerritory && Math.abs(velX) < 2);
        }
    }
    
    private void chooseTarget(double[] predictedPos, double puckX, double puckY, Ball humanPlayer) {
        if (isDefending) {
            // Defensive positioning
            targetX = Math.max(1100, Math.min(1300, predictedPos[0] - 50));
            targetY = Math.max(250, Math.min(650, predictedPos[1]));
            
            // Stay between puck and goal
            if (puckX > aiMallet.getXPosition()) {
                targetY = GOAL_CENTER_Y + (puckY - GOAL_CENTER_Y) * 0.8;
            }
        } else {
            // Offensive positioning
            if (canInterceptPuck(puckX, puckY, predictedPos)) {
                // Go for interception
                targetX = predictedPos[0] - 30;
                targetY = predictedPos[1];
            } else {
                // Position for attack
                targetX = Math.min(1000, puckX - 80);
                targetY = puckY;
                
                // Add some unpredictability for higher difficulties
                if (difficulty >= 2) {
                    targetY += (Math.random() - 0.5) * 40;
                }
            }
        }
        
        // Apply accuracy - less accurate AI might miss the target slightly
        if (Math.random() > accuracy) {
            targetX += (Math.random() - 0.5) * 50;
            targetY += (Math.random() - 0.5) * 50;
        }
        
        // Keep within bounds
        targetX = Math.max(850, Math.min(1330, targetX));
        targetY = Math.max(220, Math.min(680, targetY));
    }
    
    private boolean canInterceptPuck(double puckX, double puckY, double[] predictedPos) {
        double distanceToPuck = Math.sqrt(
            Math.pow(puckX - aiMallet.getXPosition(), 2) + 
            Math.pow(puckY - aiMallet.getYPosition(), 2)
        );
        
        double distanceToIntercept = Math.sqrt(
            Math.pow(predictedPos[0] - aiMallet.getXPosition(), 2) + 
            Math.pow(predictedPos[1] - aiMallet.getYPosition(), 2)
        );
        
        // Can intercept if we can reach the predicted position faster than the puck
        return distanceToIntercept < distanceToPuck * 1.2;
    }
    
    private double[] predictPuckPosition(double x, double y, double velX, double velY, int frames) {
        double predX = x;
        double predY = y;
        double predVelX = velX;
        double predVelY = velY;
        
        // Simple prediction - doesn't account for all bounces
        for (int i = 0; i < frames; i++) {
            predX += predVelX;
            predY += predVelY;
            
            // Simple boundary checking
            if (predY <= 200 || predY >= 700) {
                predVelY = -predVelY;
            }
            if (predX <= 250 || predX >= 1350) {
                predVelX = -predVelX;
            }
            
            // Apply friction
            predVelX *= 0.999;
            predVelY *= 0.999;
        }
        
        return new double[]{predX, predY};
    }
    
    private void executeCurrentDecision() {
        double aiX = aiMallet.getXPosition();
        double aiY = aiMallet.getYPosition();
        
        double deltaX = targetX - aiX;
        double deltaY = targetY - aiY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        
        if (distance > 5) { // Only move if not close enough to target
            double moveSpeed = 12 * speed;
            double normalizedDX = deltaX / distance;
            double normalizedDY = deltaY / distance;
            
            double moveX = normalizedDX * moveSpeed;
            double moveY = normalizedDY * moveSpeed;
            
            // Apply movement with boundary checking
            double newX = aiX + moveX;
            double newY = aiY + moveY;
            
            newX = Math.max(850, Math.min(1330, newX));
            newY = Math.max(220, Math.min(680, newY));
            
            aiMallet.setXPosition(newX);
            aiMallet.setYPosition(newY);
        }
    }
    
    /**
     * Gets AI's current strategy for display purposes
     */
    public String getCurrentStrategy() {
        return isDefending ? "DEFENDING" : "ATTACKING";
    }
    
    /**
     * Gets AI difficulty level
     */
    public int getDifficulty() {
        return difficulty;
    }
    
    /**
     * Sets new difficulty level
     */
    public void setDifficulty(int newDifficulty) {
        this.difficulty = Math.max(1, Math.min(3, newDifficulty));
        setupDifficultyParameters();
    }
    
    /**
     * Gets AI reaction time for display
     */
    public double getReactionTime() {
        return reactionTime;
    }
    
    /**
     * Gets current target position (for debugging)
     */
    public double[] getCurrentTarget() {
        return new double[]{targetX, targetY};
    }
    
    /**
     * Resets AI state
     */
    public void reset() {
        lastDecisionTime = 0;
        isDefending = true;
        targetX = aiMallet.getXPosition();
        targetY = aiMallet.getYPosition();
    }
}
