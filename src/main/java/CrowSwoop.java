package src.main.java;

/**
 * CrowSwoop class
 * The headless swoop rules for a crow: the crow waits just above the top of
 * the screen until it has scrolled into trigger range (one descent-lead
 * ahead of the gull, so the bottom of the swoop lines up with the gull),
 * then dives down to a fixed floor and back up in a half-sine, and stays
 * gone once the swoop completes.
 *
 * @author Purdue CS
 * @version December 12, 2026
 */

public class CrowSwoop {

    // The crow enters from above the top of the screen (off-screen)
    public static final double ENTER_Y = -160;
    // The lowest point of the dive
    public static final double DIVE_FLOOR = 185;
    // Per-tick advance of the swoop phase; PI/50 sweeps the full down-and-up
    // arc in ~100 ticks
    public static final double PHASE_STEP = Math.PI / 50;
    // Draw ticks from the start of the dive to its lowest point (the quarter
    // of the half-sine where sin = 1). The trigger lead is derived from this,
    // so it stays correct even when the crow's speed is tuned.
    static final double DESCENT_TICKS = (Math.PI / 2.0) / PHASE_STEP;

    // The screen x at which the dive begins
    private final double triggerX;
    // Advances every tick from 0 to PI once the dive has started
    private double phase = -PHASE_STEP;
    // Current y of the swoop (self-animated)
    private double y = ENTER_Y;
    // The y recorded on the previous tick, used to know the travel direction
    private double previousY = ENTER_Y;
    // True once the crow has begun its dive
    private boolean started = false;
    // True once the crow has completed its swoop and flown back off-screen
    private boolean finished = false;

    /*
     * @param gullX           the gull's fixed screen x
     * @param scrollPxPerDraw how far the world scrolls per draw tick
     */
    public CrowSwoop(double gullX, double scrollPxPerDraw) {
        this.triggerX = gullX + DESCENT_TICKS * scrollPxPerDraw;
    }

    public double getTriggerX() {
        return this.triggerX;
    }

    // Advance the swoop by one draw tick, given the crow's current screen x
    public void tick(double screenX) {
        if (this.finished) {
            return;
        }
        if (!this.started) {
            if (screenX <= this.triggerX) {
                this.started = true;
                this.phase = 0;
            } else {
                // Still waiting above the top edge, hidden
                this.y = ENTER_Y;
                this.previousY = this.y;
                return;
            }
        } else {
            this.phase += PHASE_STEP;
        }
        // Once a half-sine completes the crow is back off the top and stays gone
        if (this.phase >= Math.PI) {
            this.finished = true;
            this.y = ENTER_Y;
            return;
        }
        // A half-sine over phase [0, PI]: starts at ENTER_Y, reaches DIVE_FLOOR
        // at the midpoint, and returns to ENTER_Y (off-screen) at the end.
        double swing = Math.sin(this.phase);
        this.previousY = this.y;
        this.y = ENTER_Y + (DIVE_FLOOR - ENTER_Y) * swing;
    }

    public double getY() {
        return this.y;
    }

    // True once the dive has begun
    public boolean hasStarted() {
        return this.started;
    }

    // True once the crow has flown away
    public boolean isFinished() {
        return this.finished;
    }

    // True while the crow is moving down (decides the tilt direction)
    public boolean isDescending() {
        return this.y > this.previousY;
    }
}
