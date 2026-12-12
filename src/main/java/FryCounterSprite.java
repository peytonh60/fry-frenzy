package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * FryCounterSprite class
 * The on-screen score display for collected fries. A small fries icon sits in
 * the top-right corner with the current total drawn beside it, mirroring the
 * fixed hearts in the top-left. Unlike the world {@link FrySprite}s this icon
 * never scrolls: it is always drawn at its own fixed position and ignores the
 * x/y handed in by the game panel.
 *
 * Whenever {@link #increment()} is called the counter goes up by one and the
 * icon plays a quick back-and-forth shake (a short burst of horizontal jitter)
 * as visual feedback that a fry was just collected. The shake then stops and
 * the icon returns to rest; the running total stays visible.
 *
 */

class FryCounterSprite implements Sprite {

    // The fries icon image (loaded once)
    private static BufferedImage iconImage;

    // On-screen size of the icon, in pixels
    private static final int SIZE = 36;
    // Gap between the icon and the count text
    private static final int TEXT_GAP = 8;
    // How many draw calls the shake lasts before the icon returns to rest
    private static final int SHAKE_DURATION = 8;
    // Per-frame horizontal offsets (px) used to shake the icon back and forth
    private static final int[] SHAKE_OFFSETS = {5, -5, 4, -4, 3, -3, 1, 0};

    // The icon's fixed position, measured from the right edge of the panel so it
    // stays anchored in the top-right corner regardless of window width
    private final int marginX;
    private final int screenY;
    // The headless scoring rules: seeded with the score carried over from
    // previous levels; reset returns to that base so a mid-level retry does not
    // lose the totals from earlier levels
    private final ScoreCounter counter;
    // Counts draw calls while the shake animation is playing
    private int shakeTick = 0;
    // True while the icon is mid-shake
    private boolean shaking = false;

    /*
     * FryCounterSprite constructor - loads the fries icon (only the first time),
     * records the fixed top-right offset (margin from the right edge, and the
     * top y position), and seeds the running total with the score carried over
     * from the previous levels.
     */
    public FryCounterSprite(String filename, int marginX, int screenY, int startCount) {
        this.marginX = marginX;
        this.screenY = screenY;
        this.counter = new ScoreCounter(startCount);
        if (iconImage == null) {
            try {
                iconImage = ImageIO.read(new File(filename));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Add one to the total and start the shake feedback
    public void increment() {
        counter.increment();
        shaking = true;
        shakeTick = 0;
    }

    // Add several at once (the heart item's fry bonus) and start the shake
    public void bonus(int amount) {
        counter.add(amount);
        shaking = true;
        shakeTick = 0;
    }

    // Current number of collected fries
    public int getCount() {
        return counter.getCount();
    }

    // Return the total to the carried-over base and stop any running shake
    // (used when the same level is replayed after a game over)
    public void reset() {
        counter.reset();
        shaking = false;
        shakeTick = 0;
    }

    /*
     * Overrides interface draw method.
     * The passed-in coordinates are ignored: the icon is anchored to the top-right
     * corner using the panel width, so it never moves with the scroll. While the
     * shake is active the icon (and its number) jitter horizontally for a few
     * frames, then settle.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (iconImage == null) {
            return;
        }

        // Advance / end the shake animation
        int shakeX = 0;
        if (shaking) {
            if (shakeTick >= SHAKE_DURATION) {
                shaking = false;
                shakeTick = 0;
            } else {
                shakeX = SHAKE_OFFSETS[shakeTick % SHAKE_OFFSETS.length];
                shakeTick++;
            }
        }

        // Anchor the whole cluster (icon + number) to the right edge
        String label = String.valueOf(counter.getCount());
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        FontMetrics fm = g.getFontMetrics();
        int labelW = fm.stringWidth(label);

        int iconX = frameW - marginX - SIZE - TEXT_GAP - labelW + shakeX;
        int iconY = screenY;

        g.drawImage(iconImage, iconX, iconY, SIZE, SIZE, null);

        // Draw the count just to the right of the icon, vertically centered on it
        int textX = iconX + SIZE + TEXT_GAP;
        int textY = iconY + (SIZE + fm.getAscent() - fm.getDescent()) / 2;
        g.setColor(Color.WHITE);
        g.drawString(label, textX + 1, textY + 1);
        g.setColor(new Color(60, 60, 60));
        g.drawString(label, textX, textY);
    }

    // Method to get x value for draw (not used for positioning, but required)
    @Override
    public double getX() {
        return 0;
    }

    // Method to get y value for draw (not used for positioning, but required)
    @Override
    public double getY() {
        return screenY;
    }
}
