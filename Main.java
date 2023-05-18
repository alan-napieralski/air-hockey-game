import java.awt.event.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;

public class Main {
    // private static boolean isKeyPressed = false;
    public static void main(String[] args) {
        GameArena arena = new GameArena(1600, 800); // create the arena

        // creating movable objects on the arena
        Ball p1 = new Ball(400, 450, 100, "BLUE", 1);
        Ball p2 = new Ball(1200, 450, 100, "BLUE", 1);
        Ball puck = new Ball(800, 450, 40, "BLACK", 1);
        arena.addBall(p1);
        arena.addBall(p2);
        arena.addBall(puck);

        double p1xSpeed = 0.0;
        double p1ySpeed = 0.0;

        Gameplay.makeArena(arena); // creating arena

        boolean puckMove = false;

        int score1 = 0;
        int score2 = 0;

        // starting speed of the puck
        double x = 0.0;
        double y = 0.0;
        // direction changer of the puck
        int x_dir = 1;
        int y_dir = 1;

        // goal gates
        Line gate1 = new Line(225, 310, 225, 590, 10, "GREY");
        Line gate2 = new Line(1375, 310, 1375, 590, 10, "GREY");
        // creating two opposing gates
        arena.addLine(gate1);
        arena.addLine(gate2);

        double gateTop = gate1.getYStart();
        double gateBot = gate1.getYEnd();

        Text welcome = new Text("Welcome to my Air Hokey game.", 30, 270, 100, "BLUE", 1);
        Text scoreL = new Text("0", 80, 100, 470, "BLUE", 1);
        Text scoreR = new Text("0", 80, 1450, 470, "BLUE", 1);
        arena.addText(welcome);
        arena.addText(scoreL);
        arena.addText(scoreR);

        boolean gameOn = false;

        score1 = 0;
        score2 = 0;
        boolean insideArenaP1 = true;
        boolean insideArenaP2 = true;
        boolean collided = false;
        // the while loop for the 6 point game
        boolean flag = true;
        double friction = 0.989; // making the speed 98.9% of it's original value every time the loop comes round
        while (flag) {

            // arena.pause();

            // if (arena.spacePressed()) {
            // gameOn = true;
            // }
            // if (gameOn) {
            // while (score1 == 6 || score2 == 6) {

            // getting the current position of the balls


            double p1yPos = p1.getYPosition();
            double p1xPos = p1.getXPosition();

            // allows the movement of the pallets and constantly checks wether the boundary
            // has been hit and restrains the movement if yes
            Gameplay.malletMove("p1", p1, arena);
            Gameplay.malletMove("p2", p2, arena);

            p1xSpeed = p1.getXPosition() - p1xPos;
            p1ySpeed = p1yPos - p1.getYPosition();

            // System.out.println("Speed: " + p1xSpeed + " : " + p1ySpeed);

            // checking whether the pallets are in the arena, if not restrict their movement
            // over the boundaries
            insideArenaP1 = Gameplay.isInArena("p1", p1);
            insideArenaP2 = Gameplay.isInArena("p2", p2);

            // //top and bottom walls
            // if (puck.getYPosition() < 200 || puck.getYPosition() > 700) {
            //     y_dir *= -1;
            // }
            // // left and right walls
            // if (puck.getXPosition() < 250 || puck.getXPosition() > 1350 ) {
            //     x_dir *= -1;
            // }

            // System.out.println("we herree?");
            // // hi im israel - table tings and that - SUCCESS
            if (puck.getYPosition() < 200) {// top cushion
                y_dir *= -1;
                puck.setYPosition(200);
            } else if (puck.getYPosition() > 700) {// bottom, cushion, radius of puck =20
                y_dir *= -1;
                puck.setYPosition(700);
            }
            if (puck.getXPosition() < 250) {// top cushion
                x_dir *= -1;
                puck.setXPosition(250);
            } else if (puck.getXPosition() > 1350) {// bottom, cushion, radius of puck =20
                x_dir *= -1;
                puck.setXPosition(1350);
            }

            // if (Math.abs(p1.getXPosition()-puck.getXPosition()) < 200 ||
            // Math.abs(p1.getYPosition()-puck.getYPosition()) < 200) {
            // System.out.print("Error");

            // }

            // action on collision with player
            if (p1.collides(puck)) {
                // System.out.println(Math.abs(p1.getXPosition()-puck.getXPosition()));

                double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(), p1.getYPosition(), puck.getYPosition(), p1xSpeed, p1ySpeed,
                        x, y);
                // x = list[0];
                // y = list[1];
                if(list[0] != x) {
                x_dir *= -1;
                x = list[0];
                };
                if(list[1] != y) {
                y_dir *= -1;
                y = list[1];
                };

                // x_dir *= -1;
                // y_dir *= -1;

                // x = list[0];
                // y = list[1];

                // else {
                // System.out.println(p1.getXPosition());
                // System.out.println(p1.getYPosition());
                // System.out.println(puck.getYPosition());
                // System.out.println(puck.getYPosition());
                puck.move(x*1.5, y*1.5);
            }
            puck.move(x_dir*x, y_dir*y);
                


            // cushion deflect

            System.out.println("X: " + x + " " + x_dir + " Y: " + y + " " + y_dir);

            if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot && puck.getXPosition() < 250)) {
                score1++;
                scoreL.setText(Integer.toString(score1));
                System.out.println(Integer.toString(score1));
            } else if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot
                    && puck.getXPosition() > 1350)) {
                score2++;
                scoreR.setText(Integer.toString(score2));
                System.out.println(Integer.toString(score2));
            }

            // puck.move(x, y);
            // x = x * friction;
            // y = y * friction;
            // x=x*;
        } // end of while
        
    }

    // }

    // if (p1.collides(puck) && !puckMove) {
    // puckMove = true;
    // wall = false;
    // double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(),
    // p1.getYPosition(), puck.getYPosition(),
    // 0, 0, 5, 5);
    // x = list[0];
    // y = list[1];
    // }

}
