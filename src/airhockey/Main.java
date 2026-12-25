package airhockey;

import airhockey.arena.*;
import airhockey.arena.Line;
import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;
import javax.swing.Timer;
import java.util.concurrent.TimeUnit;
import java.lang.Math;

public class Main {
    // private static boolean isKeyPressed = false;
    public static void main(String[] args) throws UnsupportedAudioFileException, IOException, LineUnavailableException
{ 

        //// Arena Design

        // create the arena
        GameArena arena = new GameArena(1600, 800); 
        //creating the arena with borders
        Rectangle border = new Rectangle(200, 150, 1200, 600, "BLUE");
        Rectangle whiteArea = new Rectangle(220, 170, 1160, 560, "WHITE");
        Line middleLine = new Line(800, 170, 800, 730, 2, "BLUE");
        Ball outline = new Ball(800, 450, 150, "BLUE");
        Ball inside = new Ball(800, 450, 148, "WHITE");
        arena.addRectangle(border);
        arena.addRectangle(whiteArea);
        arena.addLine(middleLine);
        arena.addBall(outline);
        arena.addBall(inside);
        // creating movable objects on the arena
        Ball p1 = new Ball(400, 450, 100, "RED", 1);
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

        // on-screen text
        Text topPanel = new Text("Welcome to my Air Hokey game", 30, 530, 50, "GREEN", 1);
        Text botPanel = new Text("Press Enter to start", 100, 240, 465, "GREEN", 1);
        Text scoreL = new Text("0", 80, 100, 470, "RED", 1);
        Text scoreR = new Text("0", 80, 1450, 470, "BLUE", 1);
        Text soundCtrl = new Text("Press 'o' to enable/disable sound effects", 20, 10, 780, "GREEN", 1);
        arena.addText(topPanel);
        arena.addText(botPanel);
        arena.addText(scoreL);
        arena.addText(scoreR);
        arena.addText(soundCtrl);


        //// Values

        // player 1 speed
        double p1xSpeed = 0.0;
        double p1ySpeed = 0.0;

        // player 2 speed
        double p2xSpeed = 0.0;
        double p2ySpeed = 0.0;

        // score
        int score1 = 0;
        int score2 = 0;

        // gate y positions to be used by the goal conditions
        double gateTop = gate2.getYStart();
        double gateBot = gate2.getYEnd();

        // starting speed of the puck
        double x = 0.0;
        double y = 0.0;

        int lastHit = 0; // determines the last player that hit the ball. p1 = 0, p2 = 1

        // making the speed 98.9% of it's original value every time the loop comes round
        double friction = 0.999;

        // cheats on?
        boolean cheats = false;

        boolean soundOn = true;

        // flag
        boolean gameStart = false;

        while (true) {
            // sound on / sound off
            if (arena.letterPressed('o')) {
                if (soundOn) {
                    soundOn = false;
                    for (int i=0; i<10; i++) {
                        arena.pause();
                    }
                }

                else if (!soundOn) {
                    soundOn = true;
                    for (int i=0; i<10; i++) {
                        arena.pause();
                    }
                }
            }

            System.out.println(soundOn);
            // changing text on the top of the screen
            while (!gameStart) {
                if (arena.enterPressed()) {
                    gameStart = true;
                    topPanel.setYPosition(100);
                    topPanel.setXPosition(715);
                    topPanel.setText("Game On!!!");
                    if (soundOn) {
                        // starting sound of the game
                        try {
                            File file = new File("assets/sounds/drumroll.wav");
                            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                            Clip drumroll = AudioSystem.getClip();
                            drumroll.open(audioStream);
                            drumroll.start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
                // Add a small delay to avoid excessive looping
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            botPanel.setText("");

            // end the game
            while (score1 == 6 || score2 == 6) {
                // reset
                x = 0;
                y = 0;
                GameLoop.resetPosition(p1, p2, puck, "noone");
                scoreL.setText("0");
                scoreR.setText("0");
                
                // changing the position of the text on the top of the screen
                topPanel.setXPosition(190);
                topPanel.setYPosition(50);
                botPanel.setYPosition(130);
                if (score1 == 6)
                    topPanel.setText("Player 1 won the game by scoring 6 points over " + Integer.toString(score2) + " points of its opponent");
                if (score2 == 6)
                    topPanel.setText("Player 2 won the game by scoring 6 points over " + Integer.toString(score1) + " points of its opponent");

                botPanel.setText("Press enter to start a new game!!!");
                botPanel.setSize(30);
                botPanel.setXPosition(535);
                // enter to start another game
                if (arena.enterPressed()) {
                    topPanel.setXPosition(715);
                    topPanel.setText("Game On!!!");
                    score1 = 0;
                    score2 = 0;
                    if (soundOn) {
                        try {
                            File file = new File("assets/sounds/drumroll.wav");
                            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                            Clip drumroll = AudioSystem.getClip();
                            drumroll.open(audioStream);
                            drumroll.start();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            // getting the position of p1
            double p1yPos = p1.getYPosition();
            double p1xPos = p1.getXPosition();
            // getting the position of p1
            double p2yPos = p2.getYPosition();
            double p2xPos = p2.getXPosition();
            // allows the movement of the pallets and constantly checks whether the boundary
            GameLoop.malletMove("p1", p1, arena);
            GameLoop.malletMove("p2", p2, arena);
            // getting the speed of player1 that will be applied to physics of deflection
            p1xSpeed = p1.getXPosition() - p1xPos;
            p1ySpeed = p1yPos - p1.getYPosition();
            // getting the speed of player2
            p2xSpeed = p2.getXPosition() - p2xPos;
            p2ySpeed = p2yPos - p2.getYPosition();


            //puck boundaries
            if (puck.getYPosition() < 200) { // top cushion
                y = -y;
                puck.setYPosition(200);
                // bounce sound
                if (soundOn) {
                    File file1 = new File("assets/sounds/bounce.wav");
                    AudioInputStream audioStream1 = AudioSystem.getAudioInputStream(file1);
                    Clip bounce = AudioSystem.getClip();
                    bounce.open(audioStream1);
                    bounce.start();
                }
            } 
            else if (puck.getYPosition() > 700) { // bottom, cushion, radius of puck =20
                y = -y;
                puck.setYPosition(700);
                // bounce sound
                if (soundOn) {
                    File file1 = new File("assets/sounds/bounce.wav");
                    AudioInputStream audioStream1 = AudioSystem.getAudioInputStream(file1);
                    Clip bounce = AudioSystem.getClip();
                    bounce.open(audioStream1);
                    bounce.start();
                }
            }
            // left and right cushions bounce of the puck with the exception of the gates
            else if (puck.getYPosition() <= gateTop || puck.getYPosition() >= 590) {
                if (puck.getXPosition() < 250) { // left cushion
                    x = -x;
                    puck.setXPosition(250);
                    // bounce sound
                    if (soundOn) {
                        File file1 = new File("assets/sounds/bounce.wav");
                        AudioInputStream audioStream1 = AudioSystem.getAudioInputStream(file1);
                        Clip bounce = AudioSystem.getClip();
                        bounce.open(audioStream1);
                        bounce.start();
                    }
                }
                else if (puck.getXPosition() > 1350) { // right cushion, radius of puck =20
                    x = -x;
                    // bounce sound
                    if (soundOn) {
                        File file1 = new File("assets/sounds/bounce.wav");
                        AudioInputStream audioStream1 = AudioSystem.getAudioInputStream(file1);
                        Clip bounce = AudioSystem.getClip();
                        bounce.open(audioStream1);
                        bounce.start();
                    }
                }
            }

            // action on collision with player1
            if (p1.collides(puck)) {
                // calculating the speed after deflection
                double[] list = p1.deflect(p1.getXPosition(), puck.getXPosition(), p1.getYPosition(), puck.getYPosition(), p1xSpeed, p1ySpeed, x, y); // input of the previously calculated speed of the puck
                x = list[0];
                y = list[1];

                // moving puck in the correct direciton
                puck.move(x, y); // using slightly higher speed at the collsion to avoid repetition of the execution of this if statement

                lastHit = 0;

                // hit sound
                if (soundOn) {
                    File file4 = new File("assets/sounds/hit.wav");
                    AudioInputStream audioStream4 = AudioSystem.getAudioInputStream(file4);
                    Clip hit = AudioSystem.getClip();
                    hit.open(audioStream4);
                    hit.start();
                }
            }

            // action on collision with player2
            else if (p2.collides(puck)) {
                // calculating the speed after deflection
                double[] list = p2.deflect(p2.getXPosition(), puck.getXPosition(), p2.getYPosition(), puck.getYPosition(), p2xSpeed, p2ySpeed, x, y); // input of the previously calculated speed of the puck
                x = list[0];
                y = list[1];

                // moving puck in the correct direciton
                puck.move(x, y); // using slightly higher speed at the collsion to avoid repetition of the execution of this if statement

                lastHit = 1;

                // hit sound
                if (soundOn) {
                    File file4 = new File("assets/sounds/hit.wav");
                    AudioInputStream audioStream4 = AudioSystem.getAudioInputStream(file4);
                    Clip hit = AudioSystem.getClip();
                    hit.open(audioStream4);
                    hit.start();
                }
            }

            // finally moving the puck with correct values
            puck.move(x, y);



            // scoring system
            if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot && puck.getXPosition() < 140)) {
                // fanfare after each point
                if (soundOn) {
                    File file3 = new File("assets/sounds/fanfare.wav");
                    AudioInputStream audioStream3 = AudioSystem.getAudioInputStream(file3);
                    Clip fanfare = AudioSystem.getClip();
                    fanfare.open(audioStream3);
                    fanfare.start();
                }

                // handling scores
                score2++;
                scoreR.setText(Integer.toString(score2));

                // top panel text

                if (lastHit == 0) {
                    topPanel.setXPosition(200);
                    topPanel.setText("Player 1 let the ball in to his gate");
                }
                else {
                    topPanel.setXPosition(900);
                    topPanel.setText("Player 2 has scored 1 point!!!");
                }
                // resetting the speed of the puck
                x = 0.0;
                y = 0.0;

                for (int i=0; i<80; i++) {
                    arena.pause();
                }
                topPanel.setText("Game On!!!");

                // reset the position of the ball in player2's favour
                GameLoop.resetPosition(p1, p2, puck, "p2");

            } 
            else if ((puck.getYPosition() >= gateTop && puck.getYPosition() <= gateBot && puck.getXPosition() >= 1410)) {
                // fanfare after each point
                if (soundOn) {
                    File file3 = new File("assets/sounds/fanfare.wav");
                    AudioInputStream audioStream3 = AudioSystem.getAudioInputStream(file3);
                    Clip fanfare = AudioSystem.getClip();
                    fanfare.open(audioStream3);
                    fanfare.start();
                }
                
                // handling scores
                score1++;
                scoreL.setText(Integer.toString(score1));
                // top panel text
                if (lastHit == 1) {
                    topPanel.setXPosition(850);
                    topPanel.setText("Player 2 let the ball in to his gate");
                }
                else {
                    topPanel.setXPosition(200);
                    topPanel.setText("Player 1 has scored 1 point!!!");
                }
                // resetting the speed of the puck
                x = 0.0;
                y = 0.0;

                for (int i=0; i<80; i++) {
                    arena.pause();
                }
                topPanel.setXPosition(715);
                topPanel.setText("Game On!!!");

                // reset the position of the ball in player1's favour
                GameLoop.resetPosition(p1, p2, puck, "p1");
            }
            // adding friction
            x = x * friction;
            y = y * friction;


            // cheating
            if (arena.letterPressed('k')) {
                cheats = true;
            }
            else if (arena.letterPressed('l')) {
                cheats = false;
            }
            if (cheats = true) {
                // spawning pucks
            }
        } // end of while
        
    }
}
