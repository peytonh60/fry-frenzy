package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * CrowSprite class
 * A flying enemy that drifts left with the scrolling world (its x is driven by
 * the camera through {@link #setX(double)}, exactly like an obstacle) while it
 * performs a single swoop: it flies in from above the top of the screen, dives
 * down to a floor at y = 185, then climbs back up and out of the top of the
 * screen and stays gone. While the crow is heading down it is drawn rotated 20
 * degrees counter-clockwise from the original; while heading back up it is
 * rotated 20 degrees clockwise. The crow plays a wing-flap animation from the
 * eight crow_*.png frames and acts as a collider: the player loses health on
 * contact (until the crow has flown away).
 *
 * @author Purdue CS
 * @version December 10, 2026
 */

class CrowSprite implements Sprite {

    // Total number of wing-flap animation frames (crow_0.png .. crow_7.png)
    private static final int FRAME_COUNT = 8;
    // Fixed on-screen scale of the 160px crow artwork.
    private static final double RESIZE = 0.7;
    // Pixels the collision rectangle is inset from each edge so the transparent
    // border baked into the PNGs is not counted as a hit.
    private static final int COLLISION_MARGIN = 50;

    // How much the angle tilts the sprite on the way down / up, in degrees.
    private static final double TILT_DEGREES = 20;

    // The wing-flap frames, loaded once per instance
    private final BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
    // Which animation frame is currently displayed
    private int frameIndex = 0;

    // x is screen-space (driven by the scroll); y is the self-managed swoop
    private double x;
    private double y;
    // The headless swoop rules (trigger lead, half-sine dive, finish)
    private final CrowSwoop swoop;
    // The y recorded on the previous draw, used to know the travel direction
    private double previousY;
    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    /*
     * CrowSprite constructor - loads the eight crow frame images from
     * frameDirectory and records the starting world x, the gull's screen x, and
     * how far the world scrolls per draw tick.
     *
     * The dive is triggered when the crow's screen x reaches
     * gullX + (DESCENT_TICKS * scrollPxPerDraw), i.e. one descent-lead ahead of
     * the gull. Because the swoop keeps drifting left while it falls, starting it
     * exactly above the gull would make the low point land behind the gull; the
     * lead ensures the bottom of the swoop intercepts the gull "right as it
     * reaches the area." Since this is derived from the crow's own dive speed, it
     * stays correct even when PHASE_STEP (the crow speed) is tuned.
     */
    public CrowSprite(String frameDirectory, int worldX, int gullX, double scrollPxPerDraw) {
        this.x = worldX;
        this.swoop = new CrowSwoop(gullX, scrollPxPerDraw);
        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                frames[i] = ImageIO.read(new File(frameDirectory + "/crow_" + i + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // Begin with the dive un-started and the crow parked just above the top
        // edge, hidden, until it scrolls into trigger range.
        this.y = CrowSwoop.ENTER_Y;
        this.previousY = this.y;
    }

    /*
     * Overrides interface draw method.
     * The passed-in x/y are ignored: x is set by the scroll (setX) and y is
     * self-animated. Each call advances the swoop phase, computes the new y,
     * plays the next flap frame, and draws the crow tilted according to whether
     * it is diving (counter-clockwise) or climbing (clockwise).
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // Once the crow has flown away it is no longer drawn or collidable.
        if (swoop.isFinished()) {
            this.lastBounds = null;
            return;
        }
        BufferedImage current = frames[frameIndex];
        if (current == null) {
            return;
        }

        // Advance the headless swoop one tick, given the crow's current screen x.
        // The crow waits just above the top of the screen until it has scrolled
        // into dive range of the gull (its screen x reaching triggerX). This is
        // what spaces the three attacks apart, since they enter the trigger zone
        // one after another as the world scrolls.
        swoop.tick(this.x);

        // Still waiting above the top edge: not drawn this tick.
        if (!swoop.hasStarted() || swoop.isFinished()) {
            this.y = CrowSwoop.ENTER_Y;
            this.previousY = this.y;
            return;
        }
        this.previousY = this.y;
        this.y = swoop.getY();
        this.frameIndex = (this.frameIndex + 1) % FRAME_COUNT;

        int drawW = (int) Math.round(current.getWidth() * RESIZE);
        int drawH = (int) Math.round(current.getHeight() * RESIZE);

        // Direction of travel decides the tilt: going down = counter-clockwise
        // (negative in Java's coordinate system), going up = clockwise (positive).
        boolean descending = swoop.isDescending();
        double angle = descending ? -Math.toRadians(TILT_DEGREES)
                : Math.toRadians(TILT_DEGREES);

        // Rotate around the sprite's center while keeping its top-left at (x, y)
        Graphics2D g2d = (Graphics2D) g.create();
        AffineTransform transform = new AffineTransform();
        transform.translate(this.x + drawW / 2.0, this.y + drawH / 2.0);
        transform.rotate(angle);
        transform.translate(-drawW / 2.0, -drawH / 2.0);
        g2d.drawImage(current, transform, null);
        g2d.dispose();

        // Collision box uses the un-rotated footprint, inset by the margin.
        this.lastBounds = new Rectangle((int) this.x + COLLISION_MARGIN, (int) this.y + COLLISION_MARGIN,
                drawW - 2 * COLLISION_MARGIN, drawH - 2 * COLLISION_MARGIN);
    }

    /*
     * Returns the crow's collision rectangle (already inset by COLLISION_MARGIN
     * during draw), or null once the crow has flown away.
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

    // Method to set x value (used for scrolling with the camera)
    public void setX(double newX) {
        this.x = newX;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.y;
    }
}
