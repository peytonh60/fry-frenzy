package src.main.java;
import java.awt.*;

/**
 * Interface Sprite
 * Default methods to implement 2d sprite objects
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

public interface Sprite {

    // Draw method -> allows inheritors to call draw
    void draw(Graphics2D g, double x, double y, int frameW, int frameH);

    // Allows inheritors to have getX and Y methods
    double getX();

    double getY();

    /*
     * Returns the sprite's current collision rectangle (already inset by the
     * class' margin so the transparent padding around the artwork is excluded).
     * Defaults to null for sprites that should not participate in collisions
     * (e.g. the on-screen hearts).
     */
    default Rectangle getBounds() {
        return null;
    }
}

