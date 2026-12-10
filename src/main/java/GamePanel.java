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
    // Collectible fries scattered through the world
    private final ArrayList<FrySprite> fries = new ArrayList<>();
    // The fries score counter, drawn on top of the world (top-right)
    private FryCounterSprite fryCounter;
    // The health/heart display, drawn on top of the world
    private final ArrayList<HeartSprite> hearts = new ArrayList<>();

    // Number of lives the player has left (starts at three)
    private int healthCount = 3;
    // True once health reaches zero: scrolling stops and the overlay shows
    private boolean gameOver = false;

    // True once the level timer expires: a white "level complete" screen shows
    private boolean levelComplete = false;
    // True once the final level finishes: the overlay reads "Victory!" instead
    private boolean victory = false;
    // The level number that was just completed (displayed on the overlay)
    private int completedLevel = 0;
    // The fry score to display on the level-complete overlay
    private int completedScore = 0;

    // The on-screen rectangle of the "continue" button (screen coordinates)
    private Rectangle continueButton;
    // Called when the continue button is clicked while the game is over
    private Runnable onContinue;
    // The on-screen rectangle of the "Next Level" button (screen coordinates)
    private Rectangle nextLevelButton;
    // Called when the next-level button is clicked while the overlay shows
    private Runnable onNextLevel;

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

        // Handle clicks on the continue and next-level buttons
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver && continueButton != null && continueButton.contains(e.getPoint())) {
                    if (onContinue != null) {
                        onContinue.run();
                    }
                }
                if (levelComplete && nextLevelButton != null && nextLevelButton.contains(e.getPoint())) {
                    if (onNextLevel != null) {
                        onNextLevel.run();
                    }
                }
            }
        });
        // Show a hand cursor while hovering either button
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean over = (gameOver && continueButton != null && continueButton.contains(e.getPoint()))
                        || (levelComplete && nextLevelButton != null && nextLevelButton.contains(e.getPoint()));
                setCursor(over ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });

        // Sets a basic timer that checks collisions and repaints on a set interval
        new Timer(64, e -> {
            if (!gameOver && !levelComplete) {
                checkCollisions();
                checkFries();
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

    // Register a collectible fry in the world
    public void addFry(FrySprite f) {
        this.fries.add(f);
    }

    /*
     * Build the fries score counter anchored to the top-right of the screen.
     * startCount seeds the running total with the score carried over from the
     * previous levels so the count accumulates across the whole game.
     */
    public void initFryCounter(String filename, int marginX, int screenY, int startCount) {
        this.fryCounter = new FryCounterSprite(filename, marginX, screenY, startCount);
    }

    // Provide a callback for the continue button
    public void setOnContinue(Runnable r) {
        this.onContinue = r;
    }

    // Provide a callback for the next-level button
    public void setOnNextLevel(Runnable r) {
        this.onNextLevel = r;
    }

    // Trigger the level-complete overlay with the given level number and score
    public void showLevelComplete(int level, int score) {
        levelComplete = true;
        victory = false;
        completedLevel = level;
        completedScore = score;
    }

    /*
     * Trigger the final overlay: same screen as a level complete, but titled
     * "Victory!" with the total score and a "Play Again" button.
     */
    public void showVictory(int totalScore) {
        levelComplete = true;
        victory = true;
        completedLevel = 0;
        completedScore = totalScore;
    }

    public boolean isLevelComplete() {
        return levelComplete;
    }

    // Set the background and ground colors (used when switching levels)
    public void setColors(Color bg, Color ground) {
        setBackground(bg);
        this.groundColor = ground;
    }

    /*
     * Remove every sprite, collider, and fry so the panel can be repopulated for
     * the next level. The player reference and HUD elements (hearts, counter) are
     * kept but their state is reset.
     */
    public void clearLevel() {
        sprites.clear();
        colliders.clear();
        fries.clear();
        player = null;
        levelComplete = false;
        victory = false;
        gameOver = false;
        completedLevel = 0;
        completedScore = 0;
        continueButton = null;
        nextLevelButton = null;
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
        if (fryCounter != null) {
            fryCounter.reset();
        }
        healthCount = hearts.size();
    }

    /*
     * Tests the player's collision rectangle against every uncollected fry. On
     * the first overlap that fry is marked collected (starting its shake-and-
     * disappear animation) and the score counter is incremented.
     */
    private void checkFries() {
        if (player == null) {
            return;
        }
        Rectangle pBounds = player.getBounds();
        if (pBounds == null) {
            return;
        }
        for (FrySprite f : fries) {
            if (f.isCollected() || f.isGone()) {
                continue;
            }
            Rectangle fBounds = f.getBounds();
            if (fBounds != null && pBounds.intersects(fBounds)) {
                f.collect();
                if (fryCounter != null) {
                    fryCounter.increment();
                }
                // Only count one fry per tick so the counter shakes once each
                return;
            }
        }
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

        // Draw the fries score counter on top of the world (top-right)
        if (fryCounter != null) {
            fryCounter.draw(g2, fryCounter.getX(), fryCounter.getY(), getWidth(), getHeight());
        }

        // Draw the game-over overlay if the player is out of health
        if (gameOver) {
            drawGameOver(g2);
        }

        // Draw the level-complete overlay if the timer expired
        if (levelComplete) {
            drawLevelComplete(g2);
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

    /*
     * Draws a full-screen white overlay with "Level N Complete!", the total fry
     * score, and a "Next Level" button centered beneath the text.
     */
    private void drawLevelComplete(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();

        // Full-screen white background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, panelW, panelH);

        // "Level N Complete!" / "Victory!" title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 36));
        FontMetrics fm = g2.getFontMetrics();
        String title = victory ? "Victory!" : "Level " + completedLevel + " Complete!";
        int titleX = (panelW - fm.stringWidth(title)) / 2;
        int titleY = panelH / 2 - 50;
        g2.drawString(title, titleX, titleY);

        // Score line
        g2.setFont(new Font("SansSerif", Font.PLAIN, 24));
        FontMetrics sfm = g2.getFontMetrics();
        String scoreText = victory ? "Total score: " + completedScore
                : "Fries collected: " + completedScore;
        int scoreX = (panelW - sfm.stringWidth(scoreText)) / 2;
        int scoreY = panelH / 2;
        g2.drawString(scoreText, scoreX, scoreY);

        // "Next Level" / "Play Again" button
        String label = victory ? "Play Again" : "Next Level";
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics bfm = g2.getFontMetrics();
        int btnW = bfm.stringWidth(label) + 50;
        int btnH = 40;
        int btnX = (panelW - btnW) / 2;
        int btnY = panelH / 2 + 40;
        nextLevelButton = new Rectangle(btnX, btnY, btnW, btnH);

        g2.setColor(new Color(60, 140, 60));
        g2.fillRect(btnX, btnY, btnW, btnH);
        g2.setColor(Color.WHITE);
        int labelX = btnX + (btnW - bfm.stringWidth(label)) / 2;
        int labelY = btnY + (btnH + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(label, labelX, labelY);
    }

    // Return the current fry count from the score counter (0 if not initialized)
    public int getFryCount() {
        return fryCounter != null ? fryCounter.getCount() : 0;
    }

    // Expose the colliders list so the game loop can prune off-screen entries
    public List<Sprite> getColliders() {
        return colliders;
    }
}
