package airhockey;

import airhockey.arena.*;
import java.awt.event.*;
import java.security.spec.ECGenParameterSpec;
import java.util.Random;

public class GameLoop
{

    // movement of the pallets taking into consideration arena boundaries
    public static void malletMove(String pNum, Ball p, GameArena arena) {

        int speed = 12;
        
        // movement of player 1
        if (pNum.equals("p1")) {
            if (arena.letterPressed('w') && p.getYPosition() > 220) {
                p.move(0, -speed);
            }
            if (arena.letterPressed('a') && p.getXPosition() > 270) {
                p.move(-speed, 0);
            }
            if (arena.letterPressed('s') && p.getYPosition() < 680) {
                p.move(0, speed);
            }
            if (arena.letterPressed('d') && p.getXPosition() < 750) {
                p.move(speed, 0);
            }
        }

        // movement of player 2
        if (pNum.equals("p2")) {
            if (arena.upPressed() && p.getYPosition() > 220) { // if w pressed and top boundry not exceeded
                p.move(0, -speed);
            }
            if (arena.leftPressed() && p.getXPosition() > 850) { // if a pressed and left boundry not exceeded
                p.move(-speed, 0);
            }
            if (arena.downPressed() && p.getYPosition() < 680) { // if s pressed and bottom boundry not exceeded
                p.move(0, speed);
            }
            if (arena.rightPressed() && p.getXPosition() < 1330) { // if d pressed and right boundry not exceeded
                p.move(speed, 0);
            }
        }
        try{
            Thread.sleep(10);
        } catch(InterruptedException e) {
            e.printStackTrace();
        }
    }

    // resets the position of the objects to start another round/game
    public static void resetPosition(Ball p1, Ball p2, Ball puck, String winner) {
        // reseting the position of the players
        p1.setXPosition(400);
        p1.setYPosition(450);
        p2.setXPosition(1200);
        p2.setYPosition(450);
        puck.setYPosition(450);

        // reset position of the puck
        puck.setYPosition(450);

        // position relative to who won
        if (winner.equals("p2"))
            puck.setXPosition(730);

        else if (winner.equals("p1")) {
            puck.setXPosition(870);
        }
        else
            puck.setXPosition(800);
    }

    // cheating codes


}