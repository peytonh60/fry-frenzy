package src.main.java;

import java.awt.*;

/**
 * JoeSprite class
 * A special pedestrian: Joe, the one person who cannot stand still. He behaves
 * exactly like a normal {@link PeopleSprite} (walking-in-place animation that
 * scrolls with the world) except that he hops straight up about 75 pixels every
 * 2 seconds. The hop uses a parabolic arc over a short airtime and then a
 * resting pause, so it reads as a deliberate jump rather than a continuous
 * bounce.
 *
 * The timing is driven by the wall clock (captured at construction) rather than
 * a per-draw tick counter, so the 2-second cadence stays correct no matter how
 * fast or slow the panel repaints.
 *
 * The panel drives drawing by calling {@code draw(g, s.getX(), s.getY(), ...)},
 * i.e. it feeds the value returned by {@code getY()} straight back into the
 * next {@code draw}. To avoid that feedback causing Joe's position to drift
 * upward over time, {@code getY()} is overridden to always report the stable
 * ground line, while {@code draw} applies the jump offset only for the current
 * frame's rendering and hit-box.
 *
 */
class JoeSprite extends PeopleSprite {

    // One full hop-and-rest cycle, in milliseconds.
    private static final long JUMP_PERIOD_MS = 2000;
    // How far Joe rises at the top of a hop (in pixels).
    private static final int JUMP_HEIGHT_PX = 75;
    // The portion of each cycle spent in the air; the rest he stands still.
    private static final long JUMP_AIRTIME_MS = 600;

    // The fixed ground-line y this person stands on (never drifts).
    private final double baseY;
    // Wall-clock time the hop cycle starts counting from.
    private final long startTimeMs;

    /*
     * JoeSprite constructor. Identical arguments to {@link PeopleSprite}; the
     * passed y is remembered as the permanent ground line the hop returns to.
     */
    public JoeSprite(String frameDirectory, String name, int x, int y) {
        super(frameDirectory, name, x, y);
        this.baseY = y;
        this.startTimeMs = System.currentTimeMillis();
    }

    /*
     * Overrides the parent draw. Computes the current hop height from the wall
     * clock and draws the person that many pixels above the ground line. The
     * parent's collision bounds are rebuilt from the (offset) drawn position, so
     * Joe's hit-box travels with his jump.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        double jumpedY = yy - currentJumpHeight();
        super.draw(g, xx, jumpedY, frameW, frameH);
    }

    /*
     * Always reports the stable ground-line y. This keeps the panel's
     * draw(getX(), getY(), ...) loop from accumulating the jump offset across
     * frames; the actual airborne position exists only inside draw().
     */
    @Override
    public double getY() {
        return baseY;
    }

    /*
     * Returns how many pixels above the ground Joe should be drawn right now.
     * The hop is a smooth parabola over JUMP_AIRTIME_MS (zero at take-off and
     * landing, peaking at JUMP_HEIGHT_PX mid-flight), followed by a resting
     * pause until the next 2-second cycle begins.
     */
    private double currentJumpHeight() {
        long elapsed = System.currentTimeMillis() - startTimeMs;
        long phaseMs = elapsed % JUMP_PERIOD_MS;
        if (phaseMs >= JUMP_AIRTIME_MS) {
            // Resting on the ground for the remainder of the cycle.
            return 0;
        }
        // p in [0,1) across the airborne window; 4*p*(1-p) is a parabola that
        // is 0 at both ends and 1 at the midpoint.
        double p = (double) phaseMs / JUMP_AIRTIME_MS;
        return JUMP_HEIGHT_PX * 4.0 * p * (1.0 - p);
    }
}
