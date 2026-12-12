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
    // The per-level collectible heart item (one per level, ~20 second mark)
    private final ArrayList<HeartPickupSprite> heartPickups = new ArrayList<>();
    // Nuts thrown by level-2 squirrels; self-animating projectiles that are
    // culled once they leave the screen or strike the player.
    private final ArrayList<NutSprite> nuts = new ArrayList<>();
    // The fries score counter, drawn on top of the world (top-right)
    private FryCounterSprite fryCounter;
    // The health/heart display, drawn on top of the world
    private final ArrayList<HeartSprite> hearts = new ArrayList<>();
    // Decorative seagulls and crows flying across the start screen behind
    // the title cloud
    private final ArrayList<StartScreenBird> startBirds = new ArrayList<>();

    // The headless life rules (three hearts; game over at zero). The on-screen
    // hearts mirror this state via setEmpty().
    private final HealthState healthState = new HealthState(3);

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
    // The on-screen rectangle of the "Return to Menu" button (screen coordinates)
    private Rectangle returnToMenuButton;
    // Called when the return-to-menu button is clicked on an overlay
    private Runnable onReturnToMenu;
    // The on-screen rectangles of the start-screen buttons (screen coordinates)
    private Rectangle startButton;
    private Rectangle howToPlayButton;
    private Rectangle scoresButton;
    private Rectangle backButton;
    private Runnable onStart;
    private Runnable onBack;

    // Start screen state: shown before the first level launches
    private boolean showingStartScreen = true;
    // Rules ("How to Play") overlay state
    private boolean showingRules = false;
    // Scores overlay state
    private boolean showingScores = false;
    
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
                // Rules overlay: "OK" returns to the start screen (checked first
                // so it takes precedence over the start screen underneath)
                if (showingRules) {
                    if (backButton != null && backButton.contains(e.getPoint()) && onBack != null) {
                        onBack.run();
                    }
                    return;
                }
                if (showingScores) {
                    if (backButton != null && backButton.contains(e.getPoint()) && onBack != null) {
                        showingScores = false;
                        repaint();
                    }
                    return;
                }
                // Start screen: "Start" and "How to Play"
                if (showingStartScreen) {
                    if (startButton != null && startButton.contains(e.getPoint()) && onStart != null) {
                        onStart.run();
                    } else if (howToPlayButton != null && howToPlayButton.contains(e.getPoint())) {
                        showingRules = true;
                        repaint();
                    } else if (scoresButton != null && scoresButton.contains(e.getPoint())) {
                        showingScores = true;
                        repaint();
                    }
                    return;
                }
                if (healthState.isGameOver()) {
                    if (continueButton != null && continueButton.contains(e.getPoint())) {
                        if (onContinue != null) {
                            onContinue.run();
                        }
                    } else if (returnToMenuButton != null && returnToMenuButton.contains(e.getPoint())) {
                        if (onReturnToMenu != null) {
                            onReturnToMenu.run();
                        }
                    }
                }
                if (levelComplete) {
                    if (nextLevelButton != null && nextLevelButton.contains(e.getPoint())) {
                        if (onNextLevel != null) {
                            onNextLevel.run();
                        }
                    } else if (returnToMenuButton != null && returnToMenuButton.contains(e.getPoint())) {
                        if (onReturnToMenu != null) {
                            onReturnToMenu.run();
                        }
                    }
                }
            }
        });
        // Show a hand cursor while hovering any active button
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point p = e.getPoint();
                boolean over = false;
                if (showingRules) {
                    over = backButton != null && backButton.contains(p);
                } else if (showingScores) {
                    over = backButton != null && backButton.contains(p);
                } else if (showingStartScreen) {
                    over = (startButton != null && startButton.contains(p))
                            || (howToPlayButton != null && howToPlayButton.contains(p))
                            || (scoresButton != null && scoresButton.contains(p));
                } else {
                    over = (healthState.isGameOver() && ((continueButton != null && continueButton.contains(p))
                            || (returnToMenuButton != null && returnToMenuButton.contains(p))))
                            || (levelComplete && ((nextLevelButton != null && nextLevelButton.contains(p))
                            || (returnToMenuButton != null && returnToMenuButton.contains(p))));
                }
                setCursor(over ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });

        // Sets a basic timer that checks collisions and repaints on a set interval
        new Timer(64, e -> {
            if (!showingStartScreen && !showingRules && !showingScores && !healthState.isGameOver() && !levelComplete) {
                checkCollisions();
                checkFries();
                checkHeartPickups();
            }
            repaint();
        }).start();
    }

    // Provide a callback for the "Start" button on the start screen
    public void setOnStart(Runnable r) {
        this.onStart = r;
    }

    // Provide a callback for the "Back" button on the rules overlay
    public void setOnBack(Runnable r) {
        this.onBack = r;
    }

    // Show (or hide) the start screen
    public void showStartScreen(boolean show) {
        this.showingStartScreen = show;
        if (show) {
            this.showingRules = false;
        }
        repaint();
    }

    // Show (or hide) the "How to Play" rules overlay
    public void showRules(boolean show) {
        this.showingRules = show;
        repaint();
    }

    // True while the start screen is visible (used to pause the game loop)
    public boolean isShowingStartScreen() {
        return showingStartScreen;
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

    // Register the level's collectible heart item
    public void addHeartPickup(HeartPickupSprite h) {
        this.heartPickups.add(h);
    }

    // Register a squirrel-launched nut projectile to update, draw, and collide
    public void addNut(NutSprite n) {
        this.nuts.add(n);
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

    // Provide a callback for the return-to-menu button
    public void setOnReturnToMenu(Runnable r) {
        this.onReturnToMenu = r;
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

    // True while the victory overlay (after the final level) is showing
    public boolean isVictory() {
        return levelComplete && victory;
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
        heartPickups.clear();
        nuts.clear();
        player = null;
        levelComplete = false;
        victory = false;
        healthState.reset();
        showingRules = false;
        showingStartScreen = false;
        showingScores = false;
        completedLevel = 0;
        completedScore = 0;
        continueButton = null;
        nextLevelButton = null;
        returnToMenuButton = null;
        startButton = null;
        howToPlayButton = null;
        scoresButton = null;
        backButton = null;
        startBirds.clear();
    }

    // Build the fixed row of hearts at the top-left and set the health count
    public void initHealth(String heartFile, String emptyFile, int count) {
        hearts.clear();
        healthState.reset();
        for (int i = 0; i < count; i++) {
            int hx = HEART_MARGIN_X + i * (HEART_SIZE + HEART_GAP);
            hearts.add(new HeartSprite(heartFile, emptyFile, hx, HEART_MARGIN_Y));
        }
    }

    public boolean isGameOver() {
        return healthState.isGameOver();
    }

    // Reset all health/collision state so the level can be replayed
    public void resetGame() {
        healthState.reset();
        for (HeartSprite h : hearts) {
            h.setEmpty(false);
        }
        if (fryCounter != null) {
            fryCounter.reset();
        }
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
     * Tests the player's collision rectangle against the level's heart item. On
     * contact the heart plays its shake-and-disappear animation (like a fry) and
     * the headless HeartPickup rules decide the effect: below full health the
     * gull regains one heart (refilling the last emptied one); at full health
     * the pickup is worth a bonus of extra fries instead.
     */
    private void checkHeartPickups() {
        if (player == null) {
            return;
        }
        Rectangle pBounds = player.getBounds();
        if (pBounds == null) {
            return;
        }
        for (HeartPickupSprite h : heartPickups) {
            if (h.isCollected() || h.isGone()) {
                continue;
            }
            Rectangle hBounds = h.getBounds();
            if (hBounds != null && pBounds.intersects(hBounds)) {
                h.collect();
                if (HeartPickup.shouldHeal(healthState.getHealthCount(), healthState.getMaxHearts())) {
                    int refilled = healthState.gainHealth();
                    if (refilled >= 0 && refilled < hearts.size()) {
                        hearts.get(refilled).setEmpty(false);
                    }
                } else if (fryCounter != null) {
                    fryCounter.bonus(HeartPickup.BONUS_FRIES);
                }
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
        int emptied = healthState.loseHealth();
        // The returned index is the rightmost still-filled heart, if any
        if (emptied >= 0 && emptied < hearts.size()) {
            hearts.get(emptied).setEmpty(true);
        }
    }

    // Method that loops through all sprites and draws them every time repaint is called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Rules overlay takes top precedence: draw the start screen behind it,
        // then the popup on top
        if (showingRules) {
            if (showingStartScreen) {
                drawStartScreen(g2);
            }
            drawRules(g2);
            return;
        }
        // Scores overlay
        if (showingScores) {
            drawScores(g2);
            return;
        }
        // Start screen
        if (showingStartScreen) {
            drawStartScreen(g2);
            return;
        }

        // Loop through sprites and call draw on each
        g2.setColor(groundColor);
        g2.fillRect(0, 550, this.getWidth(), this.getHeight());
        for (Sprite s : sprites) {
            s.draw(g2, s.getX(), s.getY(), getWidth(), getHeight());
        }

        // Advance, draw, and cull the squirrel nuts (and test them against the
        // gull) on this repaint tick, right after the world sprites so each
        // nut's current-frame bounds are used for the hit test.
        updateAndDrawNuts(g2);

        // Draw the hearts on top of the world
        for (HeartSprite h : hearts) {
            h.draw(g2, h.getX(), h.getY(), getWidth(), getHeight());
        }

        // Draw the fries score counter on top of the world (top-right)
        if (fryCounter != null) {
            fryCounter.draw(g2, fryCounter.getX(), fryCounter.getY(), getWidth(), getHeight());
        }

        // Draw the game-over overlay if the player is out of health
        if (healthState.isGameOver()) {
            drawGameOver(g2);
        }

        // Draw the level-complete overlay if the timer expired
        if (levelComplete) {
            drawLevelComplete(g2);
        }
    }

    // Draws the centered white "game over" box with "Continue" and
    // "Return to Menu" buttons
    private void drawGameOver(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();
        int boxW = 320;
        int boxH = 210;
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
        int titleY = boxY + 55;
        g2.drawString(title, titleX, titleY);

        // Continue button centered below the title
        String label = "Continue";
        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        FontMetrics bfm = g2.getFontMetrics();
        int btnW = bfm.stringWidth(label) + 40;
        int btnH = 36;
        int btnX = boxX + (boxW - btnW) / 2;
        int btnY = boxY + 80;
        continueButton = new Rectangle(btnX, btnY, btnW, btnH);

        g2.setColor(new Color(230, 230, 230));
        g2.fillRect(btnX, btnY, btnW, btnH);
        g2.setColor(Color.BLACK);
        g2.drawRect(btnX, btnY, btnW, btnH);
        int labelX = btnX + (btnW - bfm.stringWidth(label)) / 2;
        int labelY = btnY + (btnH + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(label, labelX, labelY);

        // Return to Menu button centered below the Continue button
        String menuLabel = "Return to Menu";
        int menuW = bfm.stringWidth(menuLabel) + 40;
        int menuX = boxX + (boxW - menuW) / 2;
        int menuY = btnY + btnH + 12;
        returnToMenuButton = new Rectangle(menuX, menuY, menuW, btnH);

        g2.setColor(new Color(230, 230, 230));
        g2.fillRect(menuX, menuY, menuW, btnH);
        g2.setColor(Color.BLACK);
        g2.drawRect(menuX, menuY, menuW, btnH);
        int menuLabelX = menuX + (menuW - bfm.stringWidth(menuLabel)) / 2;
        int menuLabelY = menuY + (btnH + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(menuLabel, menuLabelX, menuLabelY);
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

        // "Return to Menu" button centered below the primary button
        String menuLabel = "Return to Menu";
        int menuW = bfm.stringWidth(menuLabel) + 50;
        int menuX = (panelW - menuW) / 2;
        int menuY = btnY + btnH + 16;
        returnToMenuButton = new Rectangle(menuX, menuY, menuW, btnH);

        g2.setColor(new Color(120, 120, 120));
        g2.fillRect(menuX, menuY, menuW, btnH);
        g2.setColor(Color.WHITE);
        int menuLabelX = menuX + (menuW - bfm.stringWidth(menuLabel)) / 2;
        int menuLabelY = menuY + (btnH + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(menuLabel, menuLabelX, menuLabelY);
    }

    /*
     * Draws a rounded-rectangle button with a centered label and returns its
     * screen rectangle (stored on the matching field by the caller).
     */
    private void drawButton(Graphics2D g2, String label, int cx, int topY, int w, int h,
                            Color fill, Color labelColor, Font font) {
        int x = cx - w / 2;
        g2.setFont(font);
        g2.setColor(fill);
        g2.fillRoundRect(x, topY, w, h, 16, 16);
        g2.setColor(labelColor);
        FontMetrics bfm = g2.getFontMetrics();
        int labelX = x + (w - bfm.stringWidth(label)) / 2;
        int labelY = topY + (h + bfm.getAscent() - bfm.getDescent()) / 2;
        g2.drawString(label, labelX, labelY);
    }

    /*
     * Draws the full-screen start screen: the "Fry Frenzy" title, a "Start"
     * button, and a "How to Play" button. The buttons' screen rectangles are
     * captured for hit-testing and cursor feedback.
     */
    private void drawStartScreen(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();
        int startH = 56;
        int howH = 48;
        int scoreH = 48;

        // Beach-themed background matching level 1
        g2.setColor(Color.decode("#9adbdf"));
        g2.fillRect(0, 0, panelW, panelH);
        g2.setColor(Color.decode("#fff4ab"));
        g2.fillRect(0, (int) (panelH * 0.72f), panelW, panelH);

        // Decorative birds flying across the screen, behind the title cloud
        // and above the ground
        ensureStartBirds(panelW, panelH);
        for (StartScreenBird b : startBirds) {
            b.draw(g2, 0, 0, panelW, panelH);
        }

        // White cloud behind the title
        int cloudW = 546;
        int cloudH = 143;
        int cloudX = (panelW - cloudW - 40) / 2;
        int cloudTop = panelH / 2 - 110 - 87;
        drawTitleCloud(g2, cloudX, cloudTop, cloudW, cloudH);

        // Title
        g2.setColor(Color.decode("#b5651d"));
        g2.setFont(new Font("SansSerif", Font.BOLD, 64));
        FontMetrics tm = g2.getFontMetrics();
        String title = "Fry Frenzy";
        int titleX = (panelW - tm.stringWidth(title)) / 2;
        int titleY = panelH / 2 - 110;
        g2.drawString(title, titleX, titleY);

        // Subtitle
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        FontMetrics subM = g2.getFontMetrics();
        String sub = "A seagull's snack run";
        g2.drawString(sub, (panelW - subM.stringWidth(sub)) / 2, titleY + 40);

        // "Start" button (green)
        int startW = 220;
        int startTop = panelH / 2;
        drawButton(g2, "Start", panelW / 2, startTop, startW, startH,
                new Color(60, 140, 60), Color.WHITE, new Font("SansSerif", Font.BOLD, 26));
        startButton = new Rectangle(panelW / 2 - startW / 2, startTop, startW, startH);

        // "How to Play" button (neutral gray)
        int howW = 220;
        int howTop = startTop + startH + 28;
        drawButton(g2, "How to Play", panelW / 2, howTop, howW, howH,
                new Color(120, 120, 120), Color.WHITE, new Font("SansSerif", Font.BOLD, 22));
        howToPlayButton = new Rectangle(panelW / 2 - howW / 2, howTop, howW, howH);

        // "Scores" button (neutral gray)
        int scoreW = 220;
        int scoreTop = howTop + howH + 28;
        drawButton(g2, "Scores", panelW / 2, scoreTop, scoreW, scoreH,
                new Color(120, 120, 120), Color.WHITE, new Font("SansSerif", Font.BOLD, 22));
        scoresButton = new Rectangle(panelW / 2 - scoreW / 2, scoreTop, scoreW, scoreH);
    }

    /*
     * Draws the "Rules" popup over the start screen, with a semi-opaque white
     * panel listing the game rules and an "OK" button that dismisses it.
     */
    private void drawRules(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();

        // Dim the screen behind the panel
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRect(0, 0, panelW, panelH);

        int boxW = 560;
        int boxH = 360;
        int boxX = (panelW - boxW) / 2;
        int boxY = (panelH - boxH) / 2;

        // White panel with a border
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 24, 24);
        g2.setColor(new Color(60, 140, 60));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 24, 24);

        // Title
        g2.setColor(new Color(60, 140, 60));
        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        FontMetrics tm = g2.getFontMetrics();
        String title = "Rules";
        int titleX = boxX + (boxW - tm.stringWidth(title)) / 2;
        int titleY = boxY + 55;
        g2.drawString(title, titleX, titleY);

        // Rules
        String[] rules = {
            "Press SPACE to Flap",
            "Avoid Obstacles",
            "Collect Fries to Win"
        };

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        FontMetrics rm = g2.getFontMetrics();
        int y = boxY + 100;
        int leftMargin = 40;
        for (String rule : rules) {
            g2.drawString("* " + rule, boxX + leftMargin, y);
            y += rm.getHeight() + 10;
        }

        // "OK" button centered near the bottom of the panel
        int okW = 180;
        int okH = 48;
        int okTop = boxY + boxH - okH - 24;
        drawButton(g2, "OK", boxX + boxW / 2, okTop, okW, okH,
                new Color(120, 120, 120), Color.WHITE, new Font("SansSerif", Font.BOLD, 22));
        backButton = new Rectangle(boxX + boxW / 2 - okW / 2, okTop, okW, okH);
    }

    /*
     * Populates the decorative start-screen flock once the panel is sized. A
     * handful of seagulls fly in both directions, each with its own altitude
     * band (from the top of the screen down to just above the ground line),
     * wobble amplitude, and speed.
     */
    private void ensureStartBirds(int panelW, int panelH) {
        if (!startBirds.isEmpty()) {
            return;
        }
        int groundTop = (int) (panelH * 0.72f);
        // Base altitudes span from the very top of the screen down to just
        // above the ground line.
        int minY = 0;
        int maxY = groundTop - 140;
        String seagulls = "src/main/resources/seagull_frames";
        // (frame directory, start x, amplitude, px/tick, scale, flip)
        startBirds.add(new StartScreenBird(seagulls, -80, minY, maxY, 18, 1.6, 0.7, false));
        startBirds.add(new StartScreenBird(seagulls, panelW / 2, minY, maxY, 24, 2.3, 0.5, true));
        startBirds.add(new StartScreenBird(seagulls, (int) (panelW * 0.75), minY, maxY, 14, 1.2, 0.85, false));
    }

    /*
     * Draws a white puffy cloud built entirely from overlapping ovals covering
     * the title area so the "Fry Frenzy" text sits on top of it. The top and
     * bottom are each formed by rows of rounded lobes, so the silhouette is
     * uniformly puffy with no flat edges.
     */
    private void drawTitleCloud(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(Color.WHITE);
        // Top row of lobes (the puffy crown)
        g2.fillOval(x, y + h / 4, w / 3, h * 3 / 4);
        g2.fillOval(x + w / 6, y, w / 3, h * 2 / 3);
        g2.fillOval(x + w / 3, y - h / 6, w / 2, h * 2 / 3);
        g2.fillOval(x + w / 2, y + h / 4, w / 3, h * 2 / 3);
        g2.fillOval(x + 2 * w / 3, y, w / 3, h * 2 / 3);
        g2.fillOval(x + 5 * w / 6, y + h / 4, w / 3, h * 3 / 4);
        // Bottom row of lobes (rounded base, no flat line)
        g2.fillOval(x + w / 6, y + h / 2, w / 3, h / 2);
        g2.fillOval(x + w / 3, y + h / 2 - 40, w / 2, h / 2 + 50);
        g2.fillOval(x + 2 * w / 3, y + h / 2, w / 3, h / 2);
    }

    private void drawScores(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();

        // Full-screen white background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, panelW, panelH);

        // Title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 36));
        FontMetrics tm = g2.getFontMetrics();
        String title = "Scores";
        int titleX = (panelW - tm.stringWidth(title)) / 2;
        int titleY = 50;
        g2.drawString(title, titleX, titleY);

        // Column layout: initials (left), fry count (center), timestamp (right)
        int colInitials = 120;
        int colFry = panelW / 2;
        int colTime = panelW - 120;

        // Header row
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        FontMetrics hfm = g2.getFontMetrics();
        int y = 130;
        g2.drawString("Initials", colInitials, y);
        g2.drawString("Fries", colFry - hfm.stringWidth("Fries") / 2, y);
        g2.drawString("Timestamp", colTime - hfm.stringWidth("Timestamp"), y);
        y += 40;

        // Data rows
        g2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        g2.setColor(new Color(60, 60, 60));
        FontMetrics dfm = g2.getFontMetrics();
        List<Score> topScores = ScoreManager.getTopScores();
        if (topScores.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.ITALIC, 20));
            FontMetrics em = g2.getFontMetrics();
            String empty = "No scores yet. Play and win to set one!";
            g2.drawString(empty, (panelW - em.stringWidth(empty)) / 2, y + 60);
        } else {
            for (Score s : topScores) {
                g2.drawString(s.getInitials(), colInitials, y);
                String fryText = String.valueOf(s.getFryCount());
                g2.drawString(fryText, colFry - dfm.stringWidth(fryText) / 2, y);
                g2.drawString(s.getTimestamp(), colTime - dfm.stringWidth(s.getTimestamp()), y);
                y += dfm.getHeight() + 18;
            }
        }
        g2.setColor(Color.BLACK);

        // Back button
        String label = "Back";
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics bfm = g2.getFontMetrics();
        int btnW = bfm.stringWidth(label) + 50;
        int btnH = 40;
        int btnX = (panelW - btnW) / 2;
        int btnY = panelH - 80;
        drawButton(g2, label, panelW / 2, btnY, btnW, btnH,
                new Color(120, 120, 120), Color.WHITE, new Font("SansSerif", Font.BOLD, 20));
        backButton = new Rectangle(btnX, btnY, btnW, btnH);
    }

    // Return the current fry count from the score counter (0 if not initialized)
    public int getFryCount() {
        return fryCounter != null ? fryCounter.getCount() : 0;
    }

    // Expose the colliders list so the game loop can prune off-screen entries
    public List<Sprite> getColliders() {
        return colliders;
    }

    // Expose the player sprite so world sprites (e.g. squirrels) can aim at it
    public Sprite getPlayer() {
        return this.player;
    }

    /*
     * True only while a level is actively being played: not on the start screen,
     * rules, or scores overlay, and not paused on a game-over or level-complete
     * overlay. Used by the squirrel to decide whether it may throw nuts.
     */
    public boolean isPlaying() {
        return !showingStartScreen && !showingRules && !showingScores
                && !healthState.isGameOver() && !levelComplete;
    }

    /*
     * Advances, draws, and culls every active nut. Nut motion is driven by each
     * nut's own draw() (wall-clock based), so this runs once per repaint tick.
     * A nut that strikes the player deals one heart of damage and is removed
     * immediately; collisions are skipped while the game-over / level-complete
     * overlays are showing so a stray nut cannot drain health during a pause.
     */
    private void updateAndDrawNuts(Graphics2D g2) {
        Rectangle pBounds = player != null ? player.getBounds() : null;
        boolean active = !healthState.isGameOver() && !levelComplete;
        for (int i = nuts.size() - 1; i >= 0; i--) {
            NutSprite nut = nuts.get(i);
            nut.draw(g2, nut.getX(), nut.getY(), getWidth(), getHeight());
            if (nut.isAlive() && active && pBounds != null && nut.getBounds() != null
                    && pBounds.intersects(nut.getBounds())) {
                nut.kill();
                loseHealth();
            }
            if (!nut.isAlive()) {
                nuts.remove(i);
            }
        }
    }
}
