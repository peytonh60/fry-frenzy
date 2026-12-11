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

    // The crow makes one swoop: it enters from above the top of the screen
    // (off-screen; ENTER_Y is well above 0 so the crow starts fully hidden),
    // dives to DIVE_FLOOR (the requested "max y val is 185"), then climbs back
    // up and out of the top of the screen and stays gone.
    private static final double ENTER_Y = -160;
    private static final double DIVE_FLOOR = 185;

    // How much the angle tilts the sprite on the way down / up, in degrees.
    private static final double TILT_DEGREES = 20;

    // Per-tick advance of the swoop phase. A larger value makes the whole dive
    // happen faster; PI/50 sweeps the full down-and-up arc in ~100 ticks.
    private static final double PHASE_STEP = Math.PI / 50;

    /*
     * Number of draw ticks it takes the crow to fall from the top of its swoop to
     * its lowest point. The vertical dive reaches DIVE_FLOOR at the half-sine
     * peak (phase = PI/2), so this is a quarter of the full PI sweep. The world
     * keeps scrolling left during the fall, so the dive must begin this many
     * horizontal-lead pixels before the crow is over the gull for the bottom of
     * the swoop to line up with the gull.
     */
    private static final double DESCENT_TICKS = (Math.PI / 2.0) / PHASE_STEP;

    // The wing-flap frames, loaded once per instance
    private final BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
    // Which animation frame is currently displayed
    private int frameIndex = 0;

    // x is screen-space (driven by the scroll); y is the self-managed swoop
    private double x;
    private double y;
    // The screen x at which this crow begins its dive (when it has scrolled to
    // roughly above the gull). Until then it waits just above the top edge.
    private final double triggerX;
    // Advances every draw() from 0 to PI to drive the single down-then-up swoop
    // once the dive has started; stays negative while the crow waits.
    private double phase;
    // The y recorded on the previous draw, used to know the travel direction
    private double previousY;
    // True once the crow has begun its dive (it was within trigger range).
    private boolean started = false;
    // True once the crow has completed its swoop and flown back off-screen; while
    // finished the crow is not drawn and has no collision box.
    private boolean finished = false;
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
        this.triggerX = gullX + DESCENT_TICKS * scrollPxPerDraw;
        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                frames[i] = ImageIO.read(new File(frameDirectory + "/crow_" + i + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // Begin with the dive un-started (phase negative) and the crow parked just
        // above the top edge, hidden, until it scrolls into trigger range.
        this.phase = -PHASE_STEP;
        this.y = ENTER_Y;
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
        if (finished) {
            return;
        }
        BufferedImage current = frames[frameIndex];
        if (current == null) {
            return;
        }

        // The crow waits just above the top of the screen until it has scrolled
        // into dive range of the gull (its screen x reaching triggerX). This is
        // what spaces the three attacks apart, since they enter the trigger zone
        // one after another as the world scrolls.
        if (!started) {
            if (this.x <= this.triggerX) {
                this.started = true;
                this.phase = 0;
            } else {
                this.y = ENTER_Y;
                this.previousY = this.y;
                return;
            }
        } else {
            this.phase += PHASE_STEP;
        }
        // Once a half-sine completes the crow is back off the top and stays gone.
        if (this.phase >= Math.PI) {
            this.finished = true;
            this.lastBounds = null;
            return;
        }
        // A half-sine over phase [0, PI]: starts at ENTER_Y, reaches DIVE_FLOOR at
        // the midpoint, and returns to ENTER_Y (off-screen) at the end.
        double swing = Math.sin(this.phase);
        this.previousY = this.y;
        this.y = ENTER_Y + (DIVE_FLOOR - ENTER_Y) * swing;
        this.frameIndex = (this.frameIndex + 1) % FRAME_COUNT;

        int drawW = (int) Math.round(current.getWidth() * RESIZE);
        int drawH = (int) Math.round(current.getHeight() * RESIZE);

        // Direction of travel decides the tilt: going down = counter-clockwise
        // (negative in Java's coordinate system), going up = clockwise (positive).
        boolean descending = this.y > this.previousY;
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
