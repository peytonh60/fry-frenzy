package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * PeopleSprite class
 * A pedestrian standing on the ground. Each person (jeff, jill, jen, jared,
 * joe) has a folder containing their walking frames. The sprite cycles through
 * its frames so the person appears to walk in place, while their x position is
 * updated externally so they scroll along with the rest of the world. People
 * are added to the panel after the obstacles so they are drawn in front when
 * they overlap.
 *
 * @author Purdue CS
 * @version December 8, 2026
 */

class PeopleSprite implements Sprite {

    // Number of walking frames each person has (frame_0 .. frame_3)
    private static final int FRAME_COUNT = 4;
    // How many draw calls each walking frame is held for (controls walk speed)
    private static final int TICKS_PER_FRAME = 8;
    // Scale factor applied to the person images
    private static final double RESIZE = 0.9;
    // Pixels the collision rectangle is inset from each edge of the drawn image
    // so the transparent border baked into the PNGs is not counted as a hit.
    private static final int COLLISION_MARGIN = 30;
    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    // The walking animation frames, loaded from the person's folder
    private final BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
    // Counts draw calls so the walk animation isn't too fast
    private int tick = 0;
    // Index of the frame currently displayed
    private int frameIndex = 0;

    // x y coordinate
    private double x;
    private double y;

    /*
     * PeopleSprite constructor - takes the directory holding the person's
     * frames (named <name>_0.png .. <name>_3.png), the image name prefix, and
     * the starting x and y values. All frames are loaded up front.
     */
    public PeopleSprite(String frameDirectory, String name, int x, int y) {
        this.x = x;
        this.y = y;
        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                frames[i] = ImageIO.read(new File(frameDirectory + "/" + name + "_" + i + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /*
     * Overrides interface draw method.
     * Uses the passed in x/y (the person's position, which the game loop keeps
     * in sync with the scrolling world), advances the walk animation, and draws
     * the current frame scaled up.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // The person's screen position is driven by the scrolling world
        this.x = xx;
        this.y = yy;

        // Advance the walk animation, holding each frame for a few ticks
        this.tick++;
        if (this.tick >= TICKS_PER_FRAME) {
            this.tick = 0;
            this.frameIndex = (this.frameIndex + 1) % FRAME_COUNT;
        }

        BufferedImage current = frames[this.frameIndex];
        int width = (int) (current.getWidth() * RESIZE);
        int height = (int) (current.getHeight() * RESIZE);

        // Draw the image at the x/y location
        int dx = (int) this.x - 30;
        int dy = (int) this.y - 30;
        g.drawImage(current, dx, dy, width, height, null);

        // Remember the drawn rectangle, inset by the collision margin so the
        // empty space around the artwork is excluded from hit detection.
        this.lastBounds = new Rectangle(dx + COLLISION_MARGIN, dy + COLLISION_MARGIN,
                width - 2 * COLLISION_MARGIN, height - 2 * COLLISION_MARGIN);
    }

    /*
     * Returns the person's collision rectangle (already inset by the
     * COLLISION_MARGIN during draw).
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
