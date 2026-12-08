package src.main.java;

import javax.swing.*;

import java.awt.*;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

public class Main {

    // Main method for the program
    public static void main(String[] args) {
        // Run the GUI
        createGUI();
    }

    /*
     * Declares the invokeLater()
     * Sets up the JFrame and GamePanel
     * Adds sprites to the GamePanel
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize JFrame
            JFrame frame = new JFrame("Fry Frenzy");

            // Initialize GamePanel to be a dark green
            GamePanel panel = new GamePanel(Color.decode("#9adbdf"), Color.decode("#fff4ab"));

            // Add 3 PixelSprites to the GamePanel
            panel.addSprite(new PixelSprite("src/main/resources/seagull_frames/seagull_0.png", 200, 200));
            panel.addSprite(new PixelSprite("src/main/resources/people/jared_frames/jared_0.png", 400, 400));
            panel.addSprite(new PixelSprite("src/main/resources/items/fries.png", 400, 100));

            // Set up the frame parameters and make visible
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.add(panel);
            frame.setVisible(true);
        });
    }
}

