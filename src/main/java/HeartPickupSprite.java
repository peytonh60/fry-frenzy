package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * HeartPickupSprite class
 * The collectible heart item that scrolls through the world once per level,
 * spawned at roughly the 20 second mark. It behaves exactly like a
 * {@link FrySprite} for movement and feedback: the x position is driven by the
 * scroll each frame, and once the gull touches it the heart plays the same
 * quick shake-and-disappear animation. What differs is the *effect* of
 * collecting it (heal vs. bonus fries), which is decided by the headless
 * {@link HeartPickup} rules when GamePanel processes the pickup.
 */

class HeartPickupSprite implements Sprite {

    // Shared heart image (loaded once and reused)
    private static BufferedImage heartImage;

    // On-screen size of a heart, in pixels (matches the HUD hearts)
    private static final int SIZE = 50;
    // Pixels the collision rectangle is inset from each edge, same as a fry
    private static final int COLLISION_MARGIN = 6;

    // How many draw calls the collect "shake" lasts before the heart vanishes
    private static final int SHAKE_DURATION = 8;
    // Per-frame horizontal offsets (in px) applied while shaking
    private static final int[] SHAKE_OFFSETS = {6, -6, 5, -5, 4, -4, 2, 0};

    // World/screen coordinates of the heart (top-left of its drawn box)
    private double x;
    private double y;

    // True once the gull has passed through this heart
    private boolean collected = false;
    // Counts draw calls during the collect shake so the animation has a length
    private int shakeTick = 0;
    // True once the shake has finished and the heart should no longer be drawn
    private boolean gone = false;

    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    /*
     * HeartPickupSprite constructor - loads the heart image (only the first
     * time) and records the starting x/y position.
     */
    public HeartPickupSprite(String filename, double x, double y) {
        this.x = x;
        this.y = y;
        if (heartImage == null) {
            try {
                heartImage = ImageIO.read(new File(filename));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /*
     * Marks the heart as collected and starts its shake-and-disappear animation.
     * After this the heart stops reporting collision bounds so it cannot be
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

    // True if the gull has already touched this heart
    public boolean isCollected() {
        return collected;
    }

    /*
     * Overrides interface draw method.
     * Draws the heart at its scrolling position. Once collected, the heart
     * jitters horizontally for a few frames and then stops being drawn.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // Keep the scrolling position in sync with the world
        this.x = xx;
        this.y = yy;

        if (heartImage == null) {
            return;
        }

        // A fully animated-out heart is no longer drawn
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
        g.drawImage(heartImage, dx, dy, SIZE, SIZE, null);

        // Remember the drawn rectangle, inset by the collision margin. Once
        // collected we report no bounds so the heart is only counted once.
        if (!collected) {
            this.lastBounds = new Rectangle(dx + COLLISION_MARGIN, dy + COLLISION_MARGIN,
                    SIZE - 2 * COLLISION_MARGIN, SIZE - 2 * COLLISION_MARGIN);
        } else {
            this.lastBounds = null;
        }
    }

    /*
     * Returns the heart's collision rectangle (already inset during draw), or
     * null once the heart has been collected.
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
