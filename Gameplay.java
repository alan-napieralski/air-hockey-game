import java.awt.event.*;
import java.security.spec.ECGenParameterSpec;

public class Gameplay
{
    
    public static void makeArena(GameArena arena) {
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
        // goal gates
        Line gate1 = new Line(225, 310, 225, 590, 10, "GREY");
        Line gate2 = new Line(1375, 310, 1375, 590, 10, "GREY");
        //creating two opposing gates
        arena.addLine(gate1);
        arena.addLine(gate2);
    }

    //determines whether the player is in the arena, returns true if that's the case
    public static boolean isInArena(String objType, Ball ball) {
        int xstart = 270;
        int p1xend = 750;
        int p2xstart = 850;
        int xend = 1330;
        int ystart = 220;
        int yend = 680;

        if (objType.equals("p1")) {
            if (ball.getXPosition() < xstart || ball.getXPosition() > p1xend || ball.getYPosition() < ystart || ball.getYPosition() > yend) {
                return false;
            }
            else
                return true;
        }
        else if (objType.equals("p2")) {
            if (ball.getXPosition() < p2xstart || ball.getXPosition() > xend || ball.getYPosition() < ystart || ball.getYPosition() > yend) {
                return false;
            }
            else
                return true;
        }
        else if (objType.equals("puck")) {
            if (ball.getXPosition() < xstart || ball.getXPosition() > xend || ball.getYPosition() < ystart || ball.getYPosition() > yend) {
                return false;
            }
            else
                return true;
        }
        return false;
    }

    // movement of the mallets taking into consideration arena boundaries
    public static boolean malletMove(String pNum, Ball p, GameArena arena) {
        boolean move = false;

        // movement of player 1
        if (pNum.equals("p1")) {
            boolean inArena = isInArena("p1", p);
            if ((arena.letterPressed('w') && arena.letterPressed('a')) && inArena) { //if w and a pressed at the same time
                p.move(-6, -6);
            }
            else if (arena.letterPressed('w') && arena.letterPressed('d') && inArena) { //if w and d pressed at the same time
                p.move(6, -6);
            }
            else if (arena.letterPressed('s') && arena.letterPressed('a') && inArena) { //if s and a pressed at the same time
                p.move(-6, 6);
            }
            else if (arena.letterPressed('s') && arena.letterPressed('d') && inArena) { //if s and d pressed at the same time
                p.move(6, 6);
            }
            else if (arena.letterPressed('w') && p.getYPosition() > 220) { //if w pressed and top boundry not exceeded
                p.move(0, -6);
            }
            else if (arena.letterPressed('s') && p.getYPosition() < 680) { //if s pressed and bottom boundry not exceeded
                p.move(0, 6);
            }
            else if (arena.letterPressed('a') && p.getXPosition() > 270) { //if a pressed and left boundry not exceeded
                p.move(-6, 0);
            }
            else if (arena.letterPressed('d') && p.getXPosition() < 750) { //if d pressed and right boundry not exceeded
                p.move(6, 0);
            }

            move = true;
        }

        // movement of player 2
        if (pNum.equals("p2")) {
            boolean inArena = isInArena("p2", p);
            if (arena.upPressed() && arena.leftPressed() && inArena) { //if up and left pressed at the same time
                p.move(-6, -6);
            }
            else if (arena.upPressed() && arena.rightPressed() && inArena) { //if up and right pressed at the same time
                p.move(6, -6);
            }
            else if (arena.downPressed() && arena.leftPressed() && inArena) { //if down and left pressed at the same time
                p.move(-6, 6);
            }
            else if (arena.downPressed() && arena.rightPressed() && inArena) { //if down and right pressed at the same time
                p.move(6, 6);
            }
            else if (arena.upPressed() && p.getYPosition() > 220) { //if w pressed and top boundry not exceeded
                p.move(0, -6);
            }
            else if (arena.downPressed() && p.getYPosition() < 680) { //if s pressed and bottom boundry not exceeded
                p.move(0, 6);
            }
            else if (arena.leftPressed() && p.getXPosition() > 850) { //if a pressed and left boundry not exceeded
                p.move(-6, 0);
            }
            else if (arena.rightPressed() && p.getXPosition() < 1330) { //if d pressed and right boundry not exceeded
                p.move(6, 0);
            }

            move = true;
        }
        try{
            Thread.sleep(10);
        } catch(InterruptedException e) {
            e.printStackTrace();
        }

        return move;
    }


}