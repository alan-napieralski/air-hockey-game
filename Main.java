 import java.awt.event.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;


public class Main{
    // private static boolean isKeyPressed = false;
    public static void main(String[] args) {
        GameArena arena = new GameArena(1600, 800); //create the arena
        
        //creating movable objects on the arena
        Ball p1 = new Ball(400, 450, 100, "BLUE", 1);
        Ball p2 = new Ball(1200, 450, 100, "BLUE", 1);
        Ball puck = new Ball(800, 450, 40, "BLACK", 1);
        arena.addBall(p1);
        arena.addBall(p2);
        arena.addBall(puck);

        double p1xSpeed = 0.0;
        double p1ySpeed = 0.0;

        Gameplay.makeArena(arena); //creating arena

        boolean puckMove = false;


        // starting speed of the puck
        double x = 0.0;
        double y = 0.0;
        // direction changer of the puck
        int x_dir = 1;
        int y_dir = 1;

        while (true) {
            // getting the current position of the balls
            boolean insideArenaP1 = true;
            boolean insideArenaP2 = true;
            double p1xPos = p1.getXPosition();
            double p1yPos = p1.getYPosition();
            

            //allows the movement of the pallets and constantly checks wether the boundary has been hit and restrains the movement if yes
            if (insideArenaP1) {
                Gameplay.malletMove("p1", p1, arena);
            }
            if (insideArenaP2) {
                Gameplay.malletMove("p2", p2, arena);
            }

            p1xSpeed = p1.getXPosition() - p1xPos;
            p1ySpeed = p1yPos - p1.getYPosition();

            //System.out.println("Speed: " + p1xSpeed + " : " + p1ySpeed);

            // checking whether the pallets are in the arena, if not restrict their movement over the boundaries
            insideArenaP1 = Gameplay.isInArena("p1", p1);
            insideArenaP2 = Gameplay.isInArena("p2", p2);

            //top and bottom walls
            if (puck.getYPosition() < 220 || puck.getYPosition() > 680) {
                y_dir *= -1;
            }
            // left and right walls
            if (puck.getXPosition() < 270 || puck.getXPosition() > 1330 ) {
                x_dir *= -1;
            }


            // if (Math.abs(p1.getXPosition()-puck.getXPosition()) < 200 || Math.abs(p1.getYPosition()-puck.getYPosition()) < 200) {
            //     System.out.print("Error");
                
            // }

            //action on collision with player
            if (p1.collides(puck)) {
                //System.out.println(Math.abs(p1.getXPosition()-puck.getXPosition()));
                
                double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(), p1.getYPosition(), puck.getYPosition(), p1xSpeed, p1ySpeed, x, y);
                
                x = list[0];
                y = list[1];

                x_dir *= -1;
                y_dir *= -1;


                
                // else {
                // System.out.println(p1.getXPosition());
                // System.out.println(p1.getYPosition());
                // System.out.println(puck.getYPosition());
                // System.out.println(puck.getYPosition());

            } 
                
                puck.move(x_dir*x, y_dir*y);
            
            System.out.println("X: " + x*x_dir + " Y: " + y*y_dir);
        }
            
            
            // if (p1.collides(puck) && !puckMove) {
            //     puckMove = true;
            //     wall = false;
            //     double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(), p1.getYPosition(), puck.getYPosition(),
            //     0, 0, 5, 5);
            //     x = list[0];
            //     y = list[1];
            // }
            
            
            
            

    
    }
}
