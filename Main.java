import java.awt.event.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;

public class Main {
    // private static boolean isKeyPressed = false;
    public static void main(String[] args) {

        //// Arena Design

        // create the arena
        GameArena arena = new GameArena(1600, 800); 
        //creating the arena with borders
        Rectangle border = new Rectangle(200, 150, 1200, 600, "BLUE");
        Rectangle whiteArea = new Rectangle(220, 170, 1160, 560, "WHITE");
        Line middleLine = new Line(799, 170, 799, 730, 2, "BLUE");
        Ball outline = new Ball(800, 450, 150, "BLUE");
        Ball inside = new Ball(800, 450, 148, "WHITE");
        arena.addRectangle(border);
        arena.addRectangle(whiteArea);
        arena.addLine(middleLine);
        arena.addBall(outline);
        arena.addBall(inside);
        // creating movable objects on the arena
        Ball p1 = new Ball(400, 450, 100, "BLUE", 1);
        Ball p2 = new Ball(1200, 450, 100, "BLUE", 1);
        Ball puck = new Ball(800, 450, 40, "BLACK", 1);
        arena.addBall(p1);
        arena.addBall(p2);
        arena.addBall(puck);

        // goal gates
        Line gate1 = new Line(225, 310, 225, 590, 10, "GREY");
        Line gate2 = new Line(1375, 310, 1375, 590, 10, "GREY");
        // creating two opposing gates
        arena.addLine(gate1);
        arena.addLine(gate2);

        // gate y positions to be used by the goal conditions
        double gateTop = gate1.getYStart();
        double gateBot = gate1.getYEnd();

        // on-screen text
        Text welcome = new Text("Welcome to my Air Hokey game.", 30, 530, 100, "BLUE", 1);
        Text scoreL = new Text("0", 80, 100, 470, "BLUE", 1);
        Text scoreR = new Text("0", 80, 1450, 470, "BLUE", 1);
        arena.addText(welcome);
        arena.addText(scoreL);
        arena.addText(scoreR);


        //// Values

        // player speed
        double p1xSpeed = 0.0;
        double p1ySpeed = 0.0;

        // score
        int score1 = 0;
        int score2 = 0;


        // starting speed of the puck
        double x = 0.0;
        double y = 0.0;
        // direction changer of the puck
        int x_dir = 1;
        int y_dir = 1;

        boolean flag = true;

        // making the speed 98.9% of it's original value every time the loop comes round
        double friction = 0.989; 

        while (flag) {

            // getting the position of p1
            double p1yPos = p1.getYPosition();
            double p1xPos = p1.getXPosition();
            // allows the movement of the pallets and constantly checks whether the boundary
            Gameplay.malletMove("p1", p1, arena);
            Gameplay.malletMove("p2", p2, arena);
            // getting the speed of the player that will be applied to physics of deflection
            p1xSpeed = p1.getXPosition() - p1xPos;
            p1ySpeed = p1yPos - p1.getYPosition();


            //puck boundaries
            if (puck.getYPosition() < 200) { // top cushion
                y_dir *= -1;
                puck.setYPosition(200);
            } else if (puck.getYPosition() > 700) { // bottom, cushion, radius of puck =20
                y_dir *= -1;
                puck.setYPosition(700);
            }
            if (puck.getXPosition() < 250) { // top cushion
                x_dir *= -1;
                puck.setXPosition(250);
            } else if (puck.getXPosition() > 1350) { // bottom, cushion, radius of puck =20
                x_dir *= -1;
                puck.setXPosition(1350);
            }


            // action on collision with player
            if (p1.collides(puck)) {
                // calculating the speed after deflection
                double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(), p1.getYPosition(), puck.getYPosition(), p1xSpeed, p1ySpeed, x, y); // input of the previously calculated speed of the puck

                //changing the direction of the ball
                if(list[0] != x) {
                x_dir *= -1;
                x = list[0];
                };
                if(list[1] != y) {
                y_dir *= -1;
                y = list[1];
                };

                // moving puck in the correct direciton
                puck.move(x*1.5, y*1.5); // using slightly higher speed at the collsion to avoid repetition of the execution of this if statement
            }
            // finally moving the puck with correct values
            puck.move(x_dir*x, y_dir*y);

            // x = x * friction;
            // y = y * friction;

            // scoring system
            if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot && puck.getXPosition() < 250)) {
                score1++;
                scoreL.setText(Integer.toString(score1));
                GameLoop.resetPosition(p1, p2, puck, "p2");
                // resetting the speed of the puck
                x = 0.0;
                y = 0.0;
                // resetting direction changer of the puck
                x_dir = 1;
                y_dir = 1;
            } else if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot && puck.getXPosition() > 1350)) {
                score2++;
                scoreR.setText(Integer.toString(score2));
                GameLoop.resetPosition(p1, p2, puck, "p1");
                // resetting the speed of the puck
                x = 0.0;
                y = 0.0;
                // resetting direction changer of the puck
                x_dir = 1;
                y_dir = 1;
            }
            if (score1 == 6 || score2 == 6)
                break;



        } // end of while
        
    }
}
