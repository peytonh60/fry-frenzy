package src.main.java;

/**
 * PlayerPhysics class
 * The headless movement rules for the player (the seagull): a flap impulse
 * that launches the gull upward, gravity that pulls it back down, a cap on
 * the falling speed (terminal velocity), and a floor the gull rests on.
 * No window or graphics are required, so the rules can be tested directly.
 * {@link SeagullSprite} uses one of these to move the gull each draw tick.
 *
 * @author Purdue CS
 * @version December 12, 2026
 */

public class PlayerPhysics {

    // Downward acceleration added to the velocity every tick
    public static final double GRAVITY = 3;
    // Maximum downward speed (terminal falling speed) in pixels per tick
    public static final double MAX_FALL_SPEED = 20;
    // Upward velocity given to the gull when it flaps (negative y is up)
    public static final double FLAP_IMPULSE = 30;

    private double y;
    // Current vertical velocity (positive is downward on screen)
    private double velocityY = 0;

    public PlayerPhysics(double y) {
        this.y = y;
    }

    // Give the gull the upward flap velocity
    public void flap() {
        this.velocityY = -FLAP_IMPULSE;
    }

    /*
     * Advance one tick: apply gravity (capped at terminal speed), move the
     * gull, then clamp it to the ceiling and floor.
     *
     * @param ceiling the top edge the gull may not pass above
     * @param floor   the bottom line the gull rests on
     */
    public void tick(double ceiling, double floor) {
        this.velocityY = Math.min(this.velocityY + GRAVITY, MAX_FALL_SPEED);
        this.y += this.velocityY;

        // At the bottom edge the gull comes to rest; at the top edge its
        // upward motion is cancelled.
        if (this.y > floor) {
            this.y = floor;
            this.velocityY = 0;
        } else if (this.y < ceiling) {
            this.y = ceiling;
            if (this.velocityY < 0) {
                this.velocityY = 0;
            }
        }
    }

    public double getY() {
        return this.y;
    }

    public double getVelocityY() {
        return this.velocityY;
    }

    // Return the gull to a starting position with no motion (game restart)
    public void reset(double y) {
        this.y = y;
        this.velocityY = 0;
    }
}
