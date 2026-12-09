package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * HeartSprite class
 * A small, static heart used for the on-screen life/health display. It always
 * draws at its own fixed screen coordinates and ignores the x/y passed in by
 * the game panel, so it stays in place while the rest of the world scrolls.
 * Each heart can be in a "filled" or "empty" state; when the player loses
 * health the GamePanel marks the rightmost hearts empty.
 *
 * @author Purdue CS
 * @version December 8, 2026
 */

class HeartSprite implements Sprite {

    // The heart image (loaded once and shared by every heart)
    private static BufferedImage heartImage;
    // The empty-heart image (loaded once and shared by every heart)
    private static BufferedImage emptyImage;
    // Fixed on-screen size of a heart, in pixels
    private static final int SIZE = 50;

    // The heart's fixed screen position (top-left corner)
    private final int screenX;
    private final int screenY;
    // Whether this heart is currently shown as empty (life lost)
    private boolean empty = false;

    /*
     * HeartSprite constructor - loads the filled and empty heart images (only
     * the first time) and records the fixed top-left screen position.
     */
    public HeartSprite(String filename, String emptyFilename, int screenX, int screenY) {
        this.screenX = screenX;
        this.screenY = screenY;
        if (heartImage == null) {
            try {
                heartImage = ImageIO.read(new File(filename));
                emptyImage = ImageIO.read(new File(emptyFilename));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Marks this heart as filled or empty
    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    /*
     * Overrides interface draw method.
     * The passed in coordinates are intentionally ignored: the heart is drawn
     * at its own fixed position and size so it never moves with the scroll.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        BufferedImage img = empty ? emptyImage : heartImage;
        if (img == null) {
            return;
        }
        g.drawImage(img, screenX, screenY, SIZE, SIZE, null);
    }

    // Method to get x value for draw
    @Override
    public double getX() {
        return this.screenX;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.screenY;
    }
}
