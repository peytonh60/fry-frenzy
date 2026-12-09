package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * SeagullSprite class
 * The player-controlled seagull. Gravity steadily increases its y value (the
 * gull sinks toward the bottom of the screen), and pressing the space bar calls
 * flap(), which launches the gull upward in a quick, continuous arc similar to
 * an object jumping under gravity, while playing a wing-flap animation using
 * the seagull frame images. The gull is kept inside the screen at all times.
 *
 * @author Purdue CS
 * @version December 8, 2026
 */

class SeagullSprite implements Sprite {

    // Total number of wing-flap animation frames
    private static final int FRAME_COUNT = 8;
    // Downward acceleration added to the vertical velocity every frame
    private static final double GRAVITY = 0.9;
    // Maximum downward speed (terminal falling speed) in pixels per frame
    private static final double MAX_FALL_SPEED = 7;
    // Upward velocity given to the gull when it flaps (negative y is up).
    // With GRAVITY above, this produces a jump roughly FLAP_BOOST pixels tall.
    private static final double FLAP_IMPULSE = 16;

    // The wing-flap animation frames, loaded from the given directory
    private final BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
    // Which animation frame is currently displayed
    private int frameIndex = 0;
    // True while the flap animation is playing
    private boolean flapping = false;

    // x y coordinate
    private double x;
    private double y;
    // Current vertical velocity (positive is downward on screen)
    private double velocityY = 0;

    /*
     * SeagullSprite constructor - takes the directory containing the frame
     * images (seagull_0.png .. seagull_7.png) and loads them all.
     * Sets the starting x and y values.
     */
    public SeagullSprite(String frameDirectory, int x, int y) {
        this.x = x;
        this.y = y;
        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                frames[i] = ImageIO.read(new File(frameDirectory + "/seagull_" + i + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /*
     * Called when the space bar is pressed. Instead of teleporting the sprite,
     * this gives it an upward velocity so gravity carries it back down in a
     * smooth jump arc. It also (re)starts the wing-flap animation.
     */
    public void flap() {
        this.velocityY = -FLAP_IMPULSE;
        this.flapping = true;
        this.frameIndex = 0;
    }

    /*
     * Overrides interface draw method.
     * The seagull's position is self-managed, so the passed in x/y are ignored;
     * frameW/frameH give the on-screen bounds used to keep the gull visible.
     * Each call applies gravity to the velocity, moves the gull, plays the wing
     * animation, and clamps the position so the sprite cannot leave the screen.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // Apply gravity, but cap the downward speed so a resting gull drifts
        // down at a steady terminal rate rather than accelerating forever.
        this.velocityY = Math.min(this.velocityY + GRAVITY, MAX_FALL_SPEED);

        // Integrate velocity into position (smooth, continuous motion)
        this.y += this.velocityY;

        BufferedImage current = frames[this.frameIndex];
        int imgW = current.getWidth();
        int imgH = current.getHeight();

        // Keep the gull on screen vertically. At the bottom edge it comes to
        // rest; at the top edge its upward motion is cancelled.
        if (this.y > frameH - imgH) {
            this.y = frameH - imgH;
            this.velocityY = 0;
        } else if (this.y < 0) {
            this.y = 0;
            if (this.velocityY < 0) {
                this.velocityY = 0;
            }
        }

        // Keep the gull on screen horizontally as well
        if (this.x < 0) {
            this.x = 0;
        } else if (this.x > frameW - imgW) {
            this.x = frameW - imgW;
        }

        // Step through the wing frames while flapping; reset to the idle
        // frame once a full cycle has played
        if (this.flapping) {
            this.frameIndex++;
            if (this.frameIndex >= FRAME_COUNT) {
                this.frameIndex = 0;
                this.flapping = false;
            }
        }

        // Draw the image at the x/y location
        g.drawImage(current, (int) this.x, (int) this.y, imgW, imgH, null);
    }

    // Method to get x value for draw
    @Override
    public double getX() {
        return this.x;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.y;
    }
}
