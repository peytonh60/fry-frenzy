package src.main.java;
import javax.swing.*;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * GamePanel class
 * A class that extends JPanel
 * Constructor sets background color, initializes the sprite array, and starts an animation timer.
 *
 * Also owns the health display (a row of hearts), per-frame collision detection
 * between the player (seagull) and the world's obstacles/people, and the
 * "game over" overlay + continue button shown once health reaches zero.
 *
 * @author Purdue CS
 * @version December 9, 2026
 */

class GamePanel extends JPanel {
    // A list that contains the sprites to be animated
    private final ArrayList<Sprite> sprites;
    private Color groundColor;

    // The player sprite whose bounds are tested against the colliders
    private Sprite player;
    // Sprites that can damage the player when overlapping it
    private final ArrayList<Sprite> colliders = new ArrayList<>();
    // The health/heart display, drawn on top of the world
    private final ArrayList<HeartSprite> hearts = new ArrayList<>();

    // Number of lives the player has left (starts at three)
    private int healthCount = 3;
    // True once health reaches zero: scrolling stops and the overlay shows
    private boolean gameOver = false;

    // The on-screen rectangle of the "continue" button (screen coordinates)
    private Rectangle continueButton;
    // Called when the continue button is clicked while the game is over
    private Runnable onContinue;

    // Geometry for the fixed row of hearts
    private static final int HEART_MARGIN_X = 20;
    private static final int HEART_MARGIN_Y = 20;
    private static final int HEART_SIZE = 40;
    private static final int HEART_GAP = 8;

    public GamePanel(Color color, Color groundColor) {
        sprites = new ArrayList<>();
        setFocusable(true);
        setBackground(color);
        this.groundColor = groundColor;

        // Handle clicks on the continue button
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver && continueButton != null && continueButton.contains(e.getPoint())) {
                    if (onContinue != null) {
                        onContinue.run();
                    }
                }
            }
        });
        // Show a hand cursor while hovering the button
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean over = gameOver && continueButton != null && continueButton.contains(e.getPoint());
                setCursor(over ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });

        // Sets a basic time that checks collisions and repaints on a set interval
        new Timer(64, e -> {
            if (!gameOver) {
                checkCollisions();
            }
            repaint();
        }).start();
    }

    // Method to add sprites to the game panel
    public void addSprite(Sprite s) {
        this.sprites.add(s);
    }

    // Register the player sprite used for collision tests
    public void setPlayer(Sprite p) {
        this.player = p;
    }

    // Register a sprite that damages the player on contact
    public void addCollider(Sprite c) {
        this.colliders.add(c);
    }

    // Provide a callback for the continue button
    public void setOnContinue(Runnable r) {
        this.onContinue = r;
    }

    // Build the fixed row of hearts at the top-left and set the health count
    public void initHealth(String heartFile, String emptyFile, int count) {
        hearts.clear();
        healthCount = count;
        for (int i = 0; i < count; i++) {
            int hx = HEART_MARGIN_X + i * (HEART_SIZE + HEART_GAP);
            hearts.add(new HeartSprite(heartFile, emptyFile, hx, HEART_MARGIN_Y));
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    // Reset all health/collision state so the level can be replayed
    public void resetGame() {
        gameOver = false;
        for (HeartSprite h : hearts) {
            h.setEmpty(false);
        }
        healthCount = hearts.size();
    }

    /*
     * Tests the player's collision rectangle against every collider. On the
     * first overlap the player loses one life, the rightmost filled heart is
     * emptied, and the collider is removed so a single wide obstacle cannot
     * drain every heart across consecutive frames.
     */
    private void checkCollisions() {
        if (player == null) {
            return;
        }
        Rectangle pBounds = player.getBounds();
        if (pBounds == null) {
            return;
        }
        for (int i = 0; i < colliders.size(); i++) {
            Rectangle cBounds = colliders.get(i).getBounds();
            if (cBounds != null && pBounds.intersects(cBounds)) {
                colliders.remove(i);
                loseHealth();
                return;
            }
        }
    }

    // Decrement health, empty the rightmost filled heart, and trigger game over
    private void loseHealth() {
        if (healthCount > 0) {
            healthCount--;
            // hearts index healthCount is the rightmost still-filled heart
            if (healthCount < hearts.size()) {
                hearts.get(healthCount).setEmpty(true);
            }
        }
        if (healthCount <= 0) {
            gameOver = true;
        }
    }

    // Method that loops through all sprites and draws them every time repaint is called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Loop through sprites and call draw on each
        g2.setColor(groundColor);
        g2.fillRect(0, 550, this.getWidth(), this.getHeight());
        for (Sprite s : sprites) {
            s.draw(g2, s.getX(), s.getY(), getWidth(), getHeight());
        }

        // Draw the hearts on top of the world
        for (HeartSprite h : hearts) {
            h.draw(g2, h.getX(), h.getY(), getWidth(), getHeight());
        }

        // Draw the game-over overlay if the player is out of health
        if (gameOver) {
            drawGameOver(g2);
        }
    }

    // Draws the centered white "game over" box and a continue button
    private void drawGameOver(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();
        int boxW = 320;
        int boxH = 180;
        int boxX = (panelW - boxW) / 2;
        int boxY = (panelH - boxH) / 2;

        // White box with a thin border
        g2.setColor(Color.WHITE);
        g2.fillRect(boxX, boxY, boxW, boxH);
        g2.setColor(Color.BLACK);
        g2.drawRect(boxX, boxY, boxW, boxH);

        // "Game Over" text, centered horizontally near the top of the box
        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        FontMetrics fm = g2.getFontMetrics();
        String title = "Game Over";
        int titleX = boxX + (boxW - fm.stringWidth(title)) / 2;
        int titleY = boxY + 60;
        g2.drawString(title, titleX, titleY);

        // Continue button centered near the bottom of the box
        String label = "Continue";
        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        FontMetrics bfm = g2.getFontMetrics();
        int btnW = bfm.stringWidth(label) + 40;
        int btnH = 36;
        int btnX = boxX + (boxW - btnW) / 2;
        int btnY = boxY + boxH - btnH - 25;
        continueButton = new Rectangle(btnX, btnY, btnW, btnH);

        g2.setColor(new Color(230, 230, 230));
        g2.fillRect(btnX, btnY, btnW, btnH);
        g2.setColor(Color.BLACK);
        g2.drawRect(btnX, btnY, btnW, btnH);
        int labelX = btnX + (btnW - bfm.stringWidth(label)) / 2;
        int labelY = btnY + (btnH + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(label, labelX, labelY);
    }

    // Expose the colliders list so the game loop can prune off-screen entries
    public List<Sprite> getColliders() {
        return colliders;
    }
}
