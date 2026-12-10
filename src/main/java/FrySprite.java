package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * FrySprite class
 * A collectible order of french fries that scrolls through the world alongside
 * the obstacles and people. The seagull "eats" a fry by flying through it. Once
 * touched the fry plays a quick back-and-forth shake (a short burst of
 * horizontal jitter) and then disappears from the screen.
 *
 * Like {@link PeopleSprite} and {@link PixelSprite}, the x position is updated
 * externally each frame so the fry scrolls with the world; the y position is
 * fixed when the fry is spawned (it stays at whatever height it appeared).
 *
 */

class FrySprite implements Sprite {

    // Shared fries image (loaded once and reused by every fry)
    private static BufferedImage fryImage;

    // On-screen size of a fry, in pixels
    private static final int SIZE = 50;
    // Pixels the collision rectangle is inset from each edge so the transparent
    // border baked into the PNG is not counted as a hit.
    private static final int COLLISION_MARGIN = 6;

    // How many draw calls the collect "shake" lasts before the fry vanishes.
    // The GamePanel timer runs at ~15 fps, so this is roughly half a second.
    private static final int SHAKE_DURATION = 8;
    // Per-frame horizontal offsets (in px) applied while shaking to make the fry
    // jitter quickly back and forth before disappearing.
    private static final int[] SHAKE_OFFSETS = {6, -6, 5, -5, 4, -4, 2, 0};

    // World/screen coordinates of the fry (top-left of its drawn box)
    private double x;
    private double y;

    // True once the gull has passed through this fry
    private boolean collected = false;
    // Counts draw calls during the collect shake so the animation has a length
    private int shakeTick = 0;
    // True once the shake has finished and the fry should no longer be drawn
    private boolean gone = false;

    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    /*
     * FrySprite constructor - loads the fries image (only the first time) and
     * records the starting x/y position.
     */
    public FrySprite(String filename, double x, double y) {
        this.x = x;
        this.y = y;
        if (fryImage == null) {
            try {
                fryImage = ImageIO.read(new File(filename));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /*
     * Marks the fry as collected and starts its shake-and-disappear animation.
     * After this the fry stops reporting collision bounds so it cannot be
     * counted twice.
     */
    public void collect() {
        this.collected = true;
        this.shakeTick = 0;
    }

    // True once the collect animation has finished and it should be removed
    public boolean isGone() {
        return gone;
    }

    // True if the gull has already touched this fry
    public boolean isCollected() {
        return collected;
    }

    /*
     * Overrides interface draw method.
     * Draws the fry at its scrolling position. Once collected, the fry jitters
     * horizontally for a few frames and then stops being drawn (disappears).
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // Keep the scrolling position in sync with the world
        this.x = xx;
        this.y = yy;

        if (fryImage == null) {
            return;
        }

        // A fully animated-out fry is no longer drawn
        if (gone) {
            return;
        }

        // Work out any horizontal shake offset for the collect animation
        int shakeX = 0;
        if (collected) {
            if (shakeTick >= SHAKE_DURATION) {
                gone = true;
                return;
            }
            shakeX = SHAKE_OFFSETS[shakeTick % SHAKE_OFFSETS.length];
            shakeTick++;
        }

        int dx = (int) this.x + shakeX;
        int dy = (int) this.y;
        g.drawImage(fryImage, dx, dy, SIZE, SIZE, null);

        // Remember the drawn rectangle, inset by the collision margin. Once
        // collected we report no bounds so the fry is only counted a single time.
        if (!collected) {
            this.lastBounds = new Rectangle(dx + COLLISION_MARGIN, dy + COLLISION_MARGIN,
                    SIZE - 2 * COLLISION_MARGIN, SIZE - 2 * COLLISION_MARGIN);
        } else {
            this.lastBounds = null;
        }
    }

    /*
     * Returns the fry's collision rectangle (already inset during draw), or
     * null once the fry has been collected.
     */
    @Override
    public Rectangle getBounds() {
        return lastBounds;
    }

    // Method to get x value for draw
    @Override
    public double getX() {
        return this.x;
    }

    // Method to set x value (used for scrolling with the world)
    public void setX(double newX) {
        this.x = newX;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.y;
    }
}
