package src.main.java;

import java.awt.*;

/**
 * NutSprite class
 * A small acorn-like projectile launched by a squirrel at the seagull. The nut
 * is drawn as a simple brown 2D oval (no image asset required).
 *
 * Motion is fully self-contained and ballistic: each nut is given a leftward
 * horizontal velocity and an upward initial vertical velocity, then gravity
 * pulls it back down. The result is a clean arc that travels to the left and
 * eventually leaves the screen, after which the panel prunes it.
 *
 * The physics is advanced by wall-clock time inside {@link #draw} (with the
 * per-frame delta clamped) so the arc looks the same regardless of how quickly
 * the panel repaints, and so a stall (a backgrounded window) does not teleport
 * the nut across the screen.
 *
 */
class NutSprite implements Sprite {

    // Half-width (pixels) of the brown oval used to draw the nut
    private static final int RADIUS = 7;
    // The nut's height is a multiple of its width. 1x makes it a perfect circle.
    private static final int HEIGHT_SCALE = 1;
    // Half-height (pixels) of the drawn nut
    private static final int HALF_HEIGHT = RADIUS * HEIGHT_SCALE;

    // Gravitational acceleration (pixels / second^2) pulling the nut down
    private static final double GRAVITY = 620.0;
    // Horizontal speed (pixels / second); always negative so the nut arcs left
    private static final double H_SPEED = 270.0;
    /*
     * Multiplier on the vertical launch velocity used to lift the arc. Peak
     * height is proportional to vy^2, so sqrt(2) makes the nut climb to roughly
     * twice the height of the unscaled trajectory.
     */
    private static final double LOFT_FACTOR = Math.sqrt(2.0);
    // Largest per-frame time step (seconds) we integrate, guarding against
    // large gaps if the repaint timer is briefly starved.
    private static final double MAX_DT = 0.05;

    // Current screen position (the nut's center)
    private double cx;
    private double cy;
    // Velocity components (pixels / second)
    private double vx;
    private double vy;

    private boolean alive = true;
    private Rectangle lastBounds;
    // Wall-clock timestamp of the last physics update
    private long lastUpdateMs;

    /*
     * NutSprite constructor.
     *
     * spawnX/spawnY are the screen coordinates the nut starts from. The nut
     * always travels left; the vertical launch velocity is solved (when the
     * target lies to the left) so the arc passes close to (targetX, targetY)
     * on the way down. When a ballistic solution is not sensible (target to the
     * right, or too close) the nut falls back to a fixed upward lob so it still
     * arcs left and off screen.
     */
    public NutSprite(double spawnX, double spawnY, double targetX, double targetY) {
        this.cx = spawnX;
        this.cy = spawnY;
        this.vx = -H_SPEED;
        this.vy = -180.0; // default gentle upward lob

        double dx = spawnX - targetX; // positive when the gull is to our left
        if (dx > 0) {
            double t = dx / H_SPEED; // time (s) to reach the gull's x
            // Solve targetY = spawnY + vy*t + 0.5*g*t^2 for vy.
            double solved = (targetY - spawnY - 0.5 * GRAVITY * t * t) / t;
            // Clamp to a sane range so it never shoots absurdly up or straight
            // down; keeps the trajectory reading as an arc.
            if (solved > -520.0 && solved < 60.0) {
                this.vy = solved;
            }
        }

        // Raise the whole arc: because peak height scales with vy^2, a sqrt(2)
        // bump on the upward velocity makes the nut reach ~2x the height.
        this.vy *= LOFT_FACTOR;

        this.lastUpdateMs = System.currentTimeMillis();
        this.lastBounds = new Rectangle((int) (cx - RADIUS), (int) (cy - HALF_HEIGHT),
                2 * RADIUS, 2 * HALF_HEIGHT);
    }

    /*
     * Advances the ballistic motion by the elapsed wall-clock time and draws
     * the brown oval. Marks the nut dead once it has left the screen (to the
     * left, or above/below the frame).
     *
     * The passed xx/yy are ignored: the nut owns its own position, which the
     * panel does not scroll (the leftward velocity already carries it away).
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        long now = System.currentTimeMillis();
        double dt = (now - lastUpdateMs) / 1000.0;
        lastUpdateMs = now;
        if (dt > MAX_DT) {
            dt = MAX_DT;
        }

        // Integrate: x = x + v*dt ; v.y = v.y + g*dt ; y = y + v.y*dt
        cx += vx * dt;
        vy += GRAVITY * dt;
        cy += vy * dt;

        // Off-screen (left of the view or well past the top/bottom): remove it.
        if (cx < -2 * RADIUS || cy < -40 || cy > frameH + 40) {
            alive = false;
            return;
        }

        int left = (int) (cx - RADIUS);
        int top = (int) (cy - HALF_HEIGHT);
        int w = 2 * RADIUS;
        int h = 2 * HALF_HEIGHT;
        g.setColor(new Color(122, 74, 34)); // brown nut
        g.fillOval(left, top, w, h);
        g.setColor(new Color(80, 48, 22));  // darker rim for a little depth
        g.drawOval(left, top, w, h);

        this.lastBounds = new Rectangle(left, top, w, h);
    }

    @Override
    public Rectangle getBounds() {
        return lastBounds;
    }

    @Override
    public double getX() {
        return cx;
    }

    @Override
    public double getY() {
        return cy;
    }

    // True while the nut is still on screen and has not yet struck the gull
    public boolean isAlive() {
        return alive;
    }

    // Mark the nut dead (used after it hits the player) so the panel prunes it
    public void kill() {
        alive = false;
    }
}
