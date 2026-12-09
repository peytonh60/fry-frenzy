package src.main.java;
import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * PixelSprite class
 * An example sprite class that reads from a PNG file and has a default animation
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

class PixelSprite implements Sprite {

    // Basic tracker for animation loop
    private int animationStep = 0;
    // x y coordinate
    private double x;
    private double y;
    // Value to scale by
    private int scale = 0;
    private double resize = DEFAULT_RESIZE;
    // Number of transparent pixel rows at the very bottom of the image. Used to
    // push the sprite down by that amount so its visible base lines up with the
    // other obstacles instead of floating above the ground line.
    private int bottomPad = 0;
    // Image to be rendered
    private BufferedImage image;
    // Sprites in this list are drawn larger than the others. The lighthouse,
    // trees, and stand are the big set pieces, so they are all included here.
    private final String[] largerFiles = {"src/main/resources/obstacles/lighthouse.png",
            "src/main/resources/obstacles/palm_tree.png", "src/main/resources/obstacles/tree.png",
            "src/main/resources/obstacles/stand.png"};

    // Fixed scale for a normal sprite and for a "larger" set-piece sprite.
    // Each obstacle type keeps the same size for the whole level.
    private static final double DEFAULT_RESIZE = 1.25;
    private static final double LARGE_RESIZE = 1.75;

    // Pixels the collision rectangle is inset from each edge of the drawn image
    // so the transparent border baked into the PNGs is not counted as a hit.
    private static final int COLLISION_MARGIN = 70;
    // The rectangle the sprite was last drawn into (screen coordinates)
    private Rectangle lastBounds;

    /*
     * PixelSprite constructor - takes an image filename, reads the image file and stores it.
     * Sets starting x and y values. Each obstacle type is assigned a fixed scale
     * (larger set pieces vs. normal), and its transparent bottom padding is
     * measured so the sprite can be vertically aligned with the others.
     */
    public PixelSprite(String filename, int x, int y) {
        this.x = x;
        this.y = y;
        resize = DEFAULT_RESIZE;
        try {
            image = ImageIO.read(new File(filename));
            for (String s : largerFiles) {
                if (s.equals(filename)) {
                    // Larger set pieces get a fixed, larger scale
                    resize = LARGE_RESIZE;
                    break;
                }
            }
            // Measure how many empty rows sit under the visible pixels
            bottomPad = measureBottomPadding(image);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
     * Counts the number of fully-transparent rows at the bottom of the image.
     * Sprites whose PNGs bake empty space beneath the artwork (e.g. the stand)
     * otherwise look like they float higher than the rest.
     */
    private static int measureBottomPadding(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        for (int y = h - 1; y >= 0; y--) {
            for (int x = 0; x < w; x++) {
                int alpha = (img.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha > 0) {
                    return h - 1 - y;
                }
            }
        }
        return 0;
    }
    /*
     * Overrides interface draw method
     * Updates x and y, calculates scale, and performs animation
     * You can set up scale such that all images are the same size if desired
     * You can also use multiple images to create animation loops!
     * You should try out multiple approaches
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        //update x and y
        this.x = xx;
        this.y = yy;

        // Calculate scale factor -> constant can be any value that works for your design
        this.scale = frameW / 300;

        // Resets animation loop -> you could also have it switch directions! Try out ideas and see what works.
        if (this.animationStep > (3 * this.scale)) {
            this.animationStep = 0;
        }

        // Convert to int for draw image and apply animation on the y axis.
        // The y value is treated as the ground line where each obstacle's
        // *visible* base should sit. Because PNGs bake different amounts of
        // empty space under the artwork (the stand's base is lifted by 15px of
        // transparency, etc.), we offset the drawn box top by the image's visible
        // height so all bases align. The umbrella (no bottom gap) and the stand
        // (a bottom gap) therefore rest on the same line.
        int px = (int) x;
        int visibleHeight = (int) Math.round((image.getHeight() - bottomPad) * resize);
        int py = (int) y - visibleHeight - animationStep * scale;

        // Draw the image at the x/y location. The image size is defined by width and height
        int width = (int) (this.image.getWidth() * resize);
        int height = (int) (this.image.getHeight() * resize);
        g.drawImage(image, px, py, width, height, null);

        // Remember the drawn rectangle, inset by the collision margin, so the
        // empty space around the artwork is excluded from hit detection.
        this.lastBounds = new Rectangle(px + COLLISION_MARGIN, py + COLLISION_MARGIN,
                width - 2 * COLLISION_MARGIN, height - 2 * COLLISION_MARGIN);
    }

    /*
     * Returns the obstacle's collision rectangle (already inset by the
     * COLLISION_MARGIN during draw).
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

    // Method to set x value (used for scrolling obstacles)
    public void setX(double newX) {
        this.x = newX;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.y;
    }
}

