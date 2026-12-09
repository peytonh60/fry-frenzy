package src.main.java;

import javax.swing.*;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * Sets up a 30 second sidescrolling game: the seagull stays at x = 200 while
 * obstacles, placed every 300 pixels in the world, scroll across the screen.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

public class Main {

    // The seagull's fixed screen x position
    private static final int SEAGULL_X = 200;
    // The y position all obstacles are drawn at
    private static final int OBSTACLE_Y = 400;
    // Horizontal spacing between obstacles in world coordinates
    private static int SPACING = 300;
    // How long the level scrolls for, in milliseconds
    private static final int DURATION_MS = 30000;
    // Scroll speed in pixels per second
    private static final double SPEED = 100;

    // Pool of obstacle images cycled through as the level is built
    private static final String[] LEVEL1_FILES = {"src/main/resources/obstacles/lighthouse.png", "src/main/resources/obstacles/palm_tree.png",
            "src/main/resources/obstacles/stand.png","src/main/resources/obstacles/umbrella.png"};
    private static final String[] LEVEL1_PEOPLE = {"src/main/resources/people/jared_frames", "src/main/resources/people/jill_frames",
            "src/main/resources/people/jen_frames", "src/main/resources/people/jeff_frames", "src/main/resources/people/joe_frames"};

    // Main method for the program
    public static void main(String[] args) {
        // Run the GUI
        createGUI();
    }

    /*
     * Declares the invokeLater()
     * Sets up the JFrame and GamePanel
     * Adds the seagull and scrolling obstacles to the GamePanel
     * Starts a game timer that moves the obstacles for 30 seconds
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize JFrame
            JFrame frame = new JFrame("Fry Frenzy");

            // Initialize GamePanel to be a dark green
            GamePanel panel = new GamePanel(Color.decode("#9adbdf"), Color.decode("#fff4ab"));

            // The seagull flies in place at x = 200 for the whole game. Its y
            // value decreases with time, and pressing the space bar makes it
            // flap its wings and increase its y value by 75 pixels.
            SeagullSprite seagull = new SeagullSprite("src/main/resources/seagull_frames",
                    SEAGULL_X, 200);
            panel.addSprite(seagull);

            // Listen for the space bar on the game panel to trigger a flap
            panel.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        seagull.flap();
                    }
                }
            });
            panel.requestFocusInWindow();

            // Place an obstacle every 300 px in the world at y = 400.
            // The world spans the total scroll distance (SPEED * 30s) plus one screen width.
            int worldLength = (int) (SPEED * DURATION_MS / 1000.0) + frame.getWidth();
            ArrayList<PixelSprite> obstacles = new ArrayList<>();
            ArrayList<Double> obstacleWorldX = new ArrayList<>();
            int fileIndex = 0;
            for (int worldX = SPACING; worldX <= worldLength; worldX += SPACING) {
                SPACING = 300 + (int) (Math.random() * 200);
                PixelSprite obstacle = new PixelSprite(LEVEL1_FILES[fileIndex % LEVEL1_FILES.length],
                        worldX, OBSTACLE_Y);
                panel.addSprite(obstacle);
                obstacles.add(obstacle);
                obstacleWorldX.add((double) worldX);
                fileIndex++;
            }

            // Set up the frame parameters and make visible
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.add(panel);
            frame.setVisible(true);

            // Game loop: shift every obstacle left by the distance the camera has
            // scrolled right, stopping after 30 seconds
            long startTime = System.currentTimeMillis();
            Timer gameTimer = new Timer(16, e -> {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed >= DURATION_MS) {
                    ((Timer) e.getSource()).stop();
                    return;
                }
                double camera = SPEED * elapsed / 1000.0;
                for (int i = 0; i < obstacles.size(); i++) {
                    obstacles.get(i).setX(obstacleWorldX.get(i) - camera);
                }
            });
            gameTimer.start();
        });
    }
}
