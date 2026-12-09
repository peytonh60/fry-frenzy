package src.main.java;

import javax.swing.*;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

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
    // The ground line (screen y) where every obstacle's visible base is anchored.
    // Sprites are drawn upward from here so their bottoms line up regardless of
    // transparent padding baked into their PNGs.
    private static final int OBSTACLE_Y = 550;
    // The y position pedestrians stand on the ground at
    private static final int PEOPLE_Y = 460;
    // Horizontal spacing between obstacles in world coordinates
    private static int SPACING = 500;
    // Average horizontal spacing between pedestrians in world coordinates
    private static final double PEOPLE_SPACING_MEAN = 300;
    // Standard deviation of the pedestrian spacing
    private static final double PEOPLE_SPACING_DEV = 250;
    // Smallest allowed gap between two pedestrians, so they never stack
    private static final double PEOPLE_SPACING_MIN = 150;
    // How long the level scrolls for, in milliseconds
    private static final int DURATION_MS = 30000;
    // Scroll speed in pixels per second
    private static final double SPEED = 150;
    // Shared source of randomness for the level generator
    private static final Random RNG = new Random();

    // Pool of obstacle images cycled through as the level is built
    private static final String[] LEVEL1_FILES = {"src/main/resources/obstacles/lighthouse.png", "src/main/resources/obstacles/palm_tree.png",
            "src/main/resources/obstacles/stand.png","src/main/resources/obstacles/umbrella.png"};

    private static final String[] LEVEL1_PEOPLE = {"src/main/resources/people/jared_frames", "src/main/resources/people/jill_frames",
            "src/main/resources/people/jen_frames", "src/main/resources/people/jeff_frames", "src/main/resources/people/joe_frames"};

    // Health display: three small hearts in a fixed horizontal row, top-left
    private static final String HEART_FILE = "src/main/resources/items/heart.png";
    private static final String EMPTY_HEART_FILE = "src/main/resources/items/empty_heart.png";
    private static final int HEART_COUNT = 3;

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

            GamePanel panel = new GamePanel(Color.decode("#9adbdf"), Color.decode("#fff4ab"));

            // The seagull flies in place at x = 200 for the whole game. Its y
            // value decreases with time, and pressing the space bar makes it flap its wings 
            SeagullSprite seagull = new SeagullSprite("src/main/resources/seagull_frames",
                    SEAGULL_X, 200);
            panel.addSprite(seagull);
            // The seagull is the sprite that takes damage on contact
            panel.setPlayer(seagull);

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
                SPACING = 500 + (int) (Math.random() * 250);
                String file = LEVEL1_FILES[fileIndex % LEVEL1_FILES.length];
                PixelSprite obstacle = new PixelSprite(file, worldX, OBSTACLE_Y);
                panel.addSprite(obstacle);
                panel.addCollider(obstacle);
                obstacles.add(obstacle);
                obstacleWorldX.add((double) worldX);
                fileIndex++;
            }

            // Spawn pedestrians on the ground. They are added AFTER the
            // obstacles, so when a person overlaps an obstacle the person is
            // drawn in front. Order is randomized and horizontal spacing is
            // normally distributed (mean 500, deviation 250, clamped to a small
            // minimum so people don't stack on top of each other).
            List<String> shuffledPeople = new ArrayList<>(Arrays.asList(LEVEL1_PEOPLE));
            Collections.shuffle(shuffledPeople);
            ArrayList<PeopleSprite> people = new ArrayList<>();
            ArrayList<Double> peopleWorldX = new ArrayList<>();
            double personX = PEOPLE_SPACING_MEAN;
            while (personX <= worldLength) {
                String folder = shuffledPeople.get(people.size() % shuffledPeople.size());
                // Derive the person's name from the folder, e.g. .../jeff_frames -> jeff
                String trimmed = folder.endsWith("/") ? folder.substring(0, folder.length() - 1) : folder;
                String base = trimmed.substring(trimmed.lastIndexOf('/') + 1);
                String name = base.replace("_frames", "");
                PeopleSprite person = new PeopleSprite(folder, name, (int) personX, PEOPLE_Y);
                panel.addSprite(person);
                panel.addCollider(person);
                people.add(person);
                peopleWorldX.add(personX);
                double gap = PEOPLE_SPACING_MEAN + RNG.nextGaussian() * PEOPLE_SPACING_DEV;
                if (gap < PEOPLE_SPACING_MIN) {
                    gap = PEOPLE_SPACING_MIN;
                }
                personX += gap;
            }

            // Initialize the fixed health display (three hearts, top-left).
            // The GamePanel draws them on top of the world and keeps them in
            // place regardless of scrolling.
            panel.initHealth(HEART_FILE, EMPTY_HEART_FILE, HEART_COUNT);

            // Set up the frame parameters and make visible
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.add(panel);
            frame.setVisible(true);

            // Camera position (pixels scrolled so far) and the time of the last
            // update. Using a delta-time accumulator instead of absolute elapsed
            // time means the world simply pauses while an obstacle/game-over
            // freeze happens, rather than jumping forward.
            final double[] camera = {0};
            final long[] lastTick = {System.currentTimeMillis()};

            // Clicking "Continue" clears the game-over state, refills health, and
            // returns the player and world to their starting positions.
            panel.setOnContinue(() -> {
                panel.resetGame();
                seagull.reset(SEAGULL_X, 200);
                camera[0] = 0;
                lastTick[0] = System.currentTimeMillis();
                // Re-register any colliders that were consumed by earlier hits
                // is intentionally skipped: a fresh run keeps remaining obstacles.
            });

            // Game loop: advance the camera and shift every obstacle and person
            // left by the scrolled distance. Scrolling is skipped while the game
            // is over so the screen freezes behind the overlay.
            Timer gameTimer = new Timer(16, e -> {
                long now = System.currentTimeMillis();
                long delta = now - lastTick[0];
                lastTick[0] = now;

                if (panel.isGameOver()) {
                    return;
                }
                if (camera[0] >= SPEED * DURATION_MS / 1000.0) {
                    ((Timer) e.getSource()).stop();
                    return;
                }
                camera[0] += SPEED * delta / 1000.0;
                for (int i = 0; i < obstacles.size(); i++) {
                    obstacles.get(i).setX(obstacleWorldX.get(i) - camera[0]);
                }
                for (int i = 0; i < people.size(); i++) {
                    people.get(i).setX(peopleWorldX.get(i) - camera[0]);
                }
            });
            gameTimer.start();
        });
    }
}
