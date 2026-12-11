package src.main.java;

import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * StartScreenBird class
 * A decorative seagull or crow that drifts across the start screen, oscillating
 * up and down as it flies. When a bird leaves one side of the screen it
 * respawns on the opposite edge at a fresh random altitude, so the flock keeps
 * cycling forever while the start screen is visible. The bird replays the same
 * wing-flap frame set as its in-game counterpart. It is purely cosmetic and
 * never participates in collision detection.
 *
 * @author Purdue CS
 * @version December 11, 2026
 */

class StartScreenBird implements Sprite {

    // Total number of wing-flap animation frames (seagull_0.png .. seagull_7.png
    // or crow_0.png .. crow_7.png, matched to the frame directory)
    private static final int FRAME_COUNT = 8;
    // Every 4th draw tick the wing-flap frame advances
    private static final int FRAME_EVERY_TICKS = 4;
    // Shared source of the random altitude/phase used when respawning
    private static final Random rng = new Random();

    private final BufferedImage[] frames = new BufferedImage[FRAME_COUNT];
    private final double scale;
    // true = the bird faces and travels to the left
    private final boolean flip;
    // Per-tick phase advance driving the vertical wobble (radians/tick)
    private final double wobbleStep;
    // Horizontal drift in pixels per draw tick
    private final double speed;
    // Peak-to-center vertical oscillation in pixels
    private final double amplitude;
    // Allowed band of base altitudes (screen y) when respawning
    private final int minY;
    private final int maxY;
    // Scaled image size
    private final int w;
    private final int h;

    // Current screen position (top-left of the unflipped image; for flipped
    // birds x is the right edge)
    private double x;
    private double baseY;
    // Wobble phase, advances by wobbleStep every draw
    private double phase;
    private int frameIndex = 0;
    private int frameTick = 0;

    /*
     * StartScreenBird constructor - loads the frame images from frameDirectory
     * (the sprite name prefix is derived from the directory, e.g.
     * "seagull_frames" -> "seagull_0.png" .. "seagull_7.png"), records the
     * starting x, the altitude band the bird may occupy, the oscillation
     * amplitude, the horizontal drift speed, the on-screen scale, and which
     * direction the bird travels.
     */
    public StartScreenBird(String frameDirectory, double x, int minY, int maxY,
                           double amplitude, double speed, double scale, boolean flip) {
        this.x = x;
        this.minY = minY;
        this.maxY = maxY;
        this.amplitude = amplitude;
        this.speed = speed;
        this.scale = scale;
        this.flip = flip;
        this.baseY = randomAltitude();
        this.phase = rng.nextDouble() * Math.PI * 2;
        this.wobbleStep = 0.05 + rng.nextDouble() * 0.03;

        // Derive the frame prefix from the directory name ("seagull_frames" -> "seagull")
        String dirName = frameDirectory.substring(frameDirectory.lastIndexOf('/') + 1);
        String prefix = dirName.endsWith("_frames")
                ? dirName.substring(0, dirName.length() - "_frames".length())
                : dirName;
        for (int i = 0; i < FRAME_COUNT; i++) {
            try {
                frames[i] = ImageIO.read(new File(frameDirectory + "/" + prefix + "_" + i + ".png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (frames[0] != null) {
            w = (int) (frames[0].getWidth() * scale);
            h = (int) (frames[0].getHeight() * scale);
        } else {
            w = 0;
            h = 0;
        }
    }

    // A random base altitude inside the bird's allowed band
    private double randomAltitude() {
        return minY + rng.nextInt(Math.max(1, maxY - minY));
    }

    /*
     * Overrides interface draw method.
     * Advances the flight (horizontal drift plus a gentle vertical wobble),
     * respawns the bird on the opposite edge once it has flown off-screen,
     * steps the wing-flap animation, and renders the current frame at the
     * bird's scaled size (mirrored when traveling left).
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        // Horizontal drift and vertical oscillation
        x += flip ? -speed : speed;
        phase += wobbleStep;
        if (flip) {
            // Flipped: x is the right edge; the bird occupies [x - w, x]
            if (x < -w) {
                x = frameW + w;
                baseY = randomAltitude();
                phase = rng.nextDouble() * Math.PI * 2;
            }
        } else {
            if (x > frameW) {
                x = -w;
                baseY = randomAltitude();
                phase = rng.nextDouble() * Math.PI * 2;
            }
        }
        double y = baseY + Math.sin(phase) * amplitude;

        // Wing-flap animation, in sync with the panel's draw timer
        frameTick++;
        if (frameTick % FRAME_EVERY_TICKS == 0) {
            frameIndex = (frameIndex + 1) % FRAME_COUNT;
        }

        if (frames[frameIndex] == null) {
            return;
        }
        AffineTransform saved = g.getTransform();
        g.translate((int) x, (int) y);
        if (flip) {
            g.scale(-1, 1);
        }
        g.scale(scale, scale);
        g.drawImage(frames[frameIndex], 0, 0, null);
        g.setTransform(saved);
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return baseY;
    }
}
