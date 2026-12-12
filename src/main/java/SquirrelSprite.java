package src.main.java;

import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * SquirrelSprite class
 * A ground-dwelling nuisance for level 2. The squirrel stands on the same line
 * as the pedestrians and scrolls left with the world (the game loop keeps its
 * x in sync), but unlike a person it is armed: every two seconds it hurls a
 * brown acorn nut at the seagull. The nut is spawned already aimed at the
 * gull's current screen position and then arcs left off screen on its own
 * (see {@link NutSprite}); the squirrel simply schedules and launches them.
 *
 * Like {@link PeopleSprite}, the squirrel exposes an inset collision rectangle
 * so its own body is a hazard the gull must avoid, in addition to the nuts.
 *
 * Nuts are launched only while the squirrel is on screen (and only during the
 * window it is visible), so an off-screen squirrel never litters the view with
 * projectiles, and the first nut arrives shortly after the squirrel appears
 * rather than after a half-finished timer phase.
 *
 */
class SquirrelSprite implements Sprite {

    // Scale factor applied to the squirrel image (height-based below)
    private static final int DRAW_HEIGHT = 96;
    // Pixels the collision rectangle is inset from each edge of the drawn image
    private static final int COLLISION_MARGIN = 18;
    // How often the squirrel throws, in milliseconds
    private static final long THROW_INTERVAL_MS = 2000;
    // Vertical offset mirroring PeopleSprite so the body sits on the ground line
    private static final int ANCHOR_OFFSET = 30;

    // The squirrel artwork
    private final BufferedImage image;
    // Pixel width of the drawn squirrel (computed once from DRAW_HEIGHT)
    private int drawWidth;

    // Current screen position
    private double x;
    private double y;

    // The panel that owns (draws and collides) the nuts we spawn
    private final GamePanel panel;

    // Wall-clock time of the last successful throw; 0 = never thrown yet
    private long lastThrowMs = 0;

    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    /*
     * SquirrelSprite constructor. imageFile is the squirrel PNG, x/y are the
     * starting screen coordinates, and panel is where spawned nuts are
     * registered for updating, drawing, and collision.
     */
    public SquirrelSprite(String imageFile, int x, int y, GamePanel panel) {
        this.x = x;
        this.y = y;
        this.panel = panel;
        BufferedImage loaded = null;
        try {
            loaded = ImageIO.read(new File(imageFile));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.image = loaded;
        if (image != null) {
            this.drawWidth = (int) ((double) image.getWidth() / image.getHeight() * DRAW_HEIGHT);
        }
    }

    /*
     * Overrides interface draw. Positions the squirrel on the scrolling world,
     * possibly launches a nut if enough time has passed and it is on screen,
     * and records the collision rectangle.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        this.x = xx;
        this.y = yy;

        maybeThrowNut();

        if (image == null) {
            this.lastBounds = null;
            return;
        }

        int dx = (int) this.x - ANCHOR_OFFSET;
        int dy = (int) this.y - ANCHOR_OFFSET;
        g.drawImage(image, dx, dy, drawWidth, DRAW_HEIGHT, null);

        this.lastBounds = new Rectangle(dx + COLLISION_MARGIN, dy + COLLISION_MARGIN,
                drawWidth - 2 * COLLISION_MARGIN, DRAW_HEIGHT - 2 * COLLISION_MARGIN);
    }

    /*
     * Launches a nut aimed at the gull if the squirrel is reasonably on screen
     * and the two-second interval has elapsed. The first on-screen frame seeds
     * the timer (no instant throw) so the cadence starts cleanly.
     */
    private void maybeThrowNut() {
        // Only act while the squirrel is within (or near) the visible view.
        boolean onScreen = x > -20 && x < panel.getWidth() + 20;
        if (!onScreen) {
            // Reset so the next appearance throws promptly rather than mid-phase.
            lastThrowMs = 0;
            return;
        }
        // Never throw while paused (start screen, overlays, game over).
        if (!panel.isPlaying()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (lastThrowMs == 0) {
            // First visible frame: start the interval without throwing yet.
            lastThrowMs = now;
            return;
        }
        if (now - lastThrowMs >= THROW_INTERVAL_MS) {
            lastThrowMs = now;
            spawnNut();
        }
    }

    /*
     * Creates a nut at roughly the squirrel's shoulder and hands it to the
     * panel, aiming at the gull's current collision-box center (with a small
     * fallback when the player has no bounds yet).
     */
    private void spawnNut() {
        if (image == null) {
            return;
        }
        double spawnX = this.x + 10;
        double spawnY = this.y - DRAW_HEIGHT * 0.5;

        double targetX = 200; // SEAGULL_X default
        double targetY = 200; // gull's resting height default
        Sprite player = panel.getPlayer();
        if (player != null) {
            Rectangle pb = player.getBounds();
            if (pb != null) {
                targetX = pb.getCenterX();
                targetY = pb.getCenterY();
            }
        }

        panel.addNut(new NutSprite(spawnX, spawnY, targetX, targetY));
    }

    @Override
    public Rectangle getBounds() {
        return lastBounds;
    }

    @Override
    public double getX() {
        return this.x;
    }

    // Used by the game loop to scroll the squirrel with the world
    public void setX(double newX) {
        this.x = newX;
    }

    @Override
    public double getY() {
        return this.y;
    }
}
