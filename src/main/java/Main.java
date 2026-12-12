package src.main.java;

import javax.swing.*;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * Sets up a three-level sidescrolling game. Each level is longer/scrolls faster
 * than the last (see LEVEL_SPEEDS), and when a level's timer expires a white
 * overlay appears showing the running fry score and a button to advance. The
 * collected-fry count carries over from level to level, while the three hearts
 * reset at the start of every level. After the third level the overlay reads
 * "Victory!" with the total score, and "Play Again" restarts from level 1.
 *
 * The seagull stays at x = 200 while a fixed set of obstacles, people, and
 * collectible fries scroll across the screen. Every collider and fry sits at a
 * hand-placed world coordinate (stored in SpriteLocations), so the exact same
 * level layout appears on every playthrough.
 *
 */

public class Main {

    // The seagull's fixed screen x position
    private static final int SEAGULL_X = 200;
    // The ground line (screen y) where every obstacle's visible base is anchored.
    // Sprites are drawn upward from here so their bottoms line up regardless of
    // transparent padding baked into their PNGs.
    private static final int OBSTACLE_Y = 550;
    // The y position pedestrians stand on the ground at
    private static final int PEOPLE_Y = 460;
    /*
     * How long each level scrolls for, in milliseconds. The durations are tuned
     * against the matching speed so each level ends shortly after its last piece
     * of content has scrolled off-screen.
     */
    private static final int[] LEVEL_DURATIONS_MS = {30000, 21000, 17000};
    // Scroll speed in pixels per second for each level — each one is faster
    private static final double[] LEVEL_SPEEDS = {150, 220, 290};
    // Fallback used if a level number is ever outside the arrays above
    private static final double DEFAULT_SPEED = 150;
    private static final int DEFAULT_DURATION_MS = 30000;

    // ── Level 1: Beach ────────────────────────────────────────────────────────
    private static final String[] LEVEL1_OBSTACLES = {
            "src/main/resources/obstacles/lighthouse.png",
            "src/main/resources/obstacles/palm_tree.png",
            "src/main/resources/obstacles/stand.png",
            "src/main/resources/obstacles/umbrella.png"
    };

    // ── Level 2: Park ─────────────────────────────────────────────────────────
    // Benches replace palm trees; trees replace lighthouses and umbrellas.
    private static final String[] LEVEL2_OBSTACLES = {
            "src/main/resources/obstacles/tree.png",
            "src/main/resources/obstacles/bench.png",
            "src/main/resources/obstacles/stand.png",
            "src/main/resources/obstacles/tree.png"
    };

    // ── Level 3: Sunset boardwalk ─────────────────────────────────────────────
    // The finale mixes every obstacle type and scrolls the fastest.
    private static final String[] LEVEL3_OBSTACLES = {
            "src/main/resources/obstacles/umbrella.png",
            "src/main/resources/obstacles/palm_tree.png",
            "src/main/resources/obstacles/bench.png",
            "src/main/resources/obstacles/lighthouse.png"
    };

    // People pool (shared between levels)
    private static final String[] PEOPLE_FOLDERS = {
            "src/main/resources/people/jared_frames",
            "src/main/resources/people/jill_frames",
            "src/main/resources/people/jen_frames",
            "src/main/resources/people/jeff_frames",
            "src/main/resources/people/joe_frames"
    };

    // Directory holding the eight crow flap frames (crow_0.png .. crow_7.png),
    // shared by every crow in every level.
    private static final String CROW_FRAMES = "src/main/resources/crow_frames";

    // Squirrel artwork (used in level 2). Squirrels stand in for two
    // pedestrians and hurl a nut at the gull every two seconds.
    private static final String SQUIRREL_FILE = "src/main/resources/sal_the_squirrel.png";
    // Squirrels sit a little lower than the pedestrians (about 50px) so the
    // cropped, transparent-background artwork rests correctly on the ground.
    private static final int SQUIRREL_Y = PEOPLE_Y + 50;
    // Indices into LEVEL2_PEOPLE_X that become squirrels instead of people.
    // 1300 reaches the gull ~5s into level 2; 4540 (~19.7s) is the last
    // pedestrian spot available within the level's 21-second runtime.
    private static final int[] LEVEL2_SQUIRREL_INDICES = {2, 8};

    // Health display: three small hearts in a fixed horizontal row, top-left
    private static final String HEART_FILE = "src/main/resources/items/heart.png";
    private static final String EMPTY_HEART_FILE = "src/main/resources/items/empty_heart.png";
    private static final int HEART_COUNT = 3;

    // When into each level (seconds) the collectible heart item appears. It
    // replaces the fry trail spot nearest this mark, so it scrolls past the
    // gull at roughly this time.
    private static final double HEART_SPAWN_SECONDS = 20;

    // The collectible fries image, shared by every world fry and the counter.
    private static final String FRIES_FILE = "src/main/resources/items/fries.png";
    // Top-right position of the fries counter icon (margin from right edge / top)
    private static final int FRY_COUNTER_MARGIN_X = 20;
    private static final int FRY_COUNTER_MARGIN_Y = 20;

    // Total number of levels in this game
    private static final int TOTAL_LEVELS = 3;

    // The fry score carried into the next level (accumulates across levels)
    private static int carriedScore = 0;

    // Main method for the program
    public static void main(String[] args) {
        createGUI();
    }

    /*
     * Declares the invokeLater(), sets up the JFrame and GamePanel, and launches
     * the first level. The level builder is re-invoked when the player clicks
     * "Next Level" on the completion overlay.
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Fry Frenzy");

            GamePanel panel = new GamePanel(Color.decode("#9adbdf"), Color.decode("#fff4ab"));
            // Lock the game to a fixed 4:3 logical canvas (800x600) so the level
            // layout — ground at y = 550, seagull at y = 200, etc. — renders
            // exactly as designed, independent of window decorations.
            panel.setPreferredSize(new Dimension(800, 600));

            // Listen for the space bar on the game panel to trigger a flap, plus
            // two developer shortcuts: "N" skips ahead to the next level and "E"
            // jumps straight to the victory screen (with its initials prompt).
            // Both are disabled while the start screen (or its rules/scores
            // overlays) is showing, since no level is active then.
            panel.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE && currentSeagull != null) {
                        currentSeagull.flap();
                    } else if (e.getKeyCode() == KeyEvent.VK_N && !panel.isShowingStartScreen()) {
                        skipToNextLevel(panel);
                    } else if (e.getKeyCode() == KeyEvent.VK_E && !panel.isShowingStartScreen()) {
                        triggerVictoryEarly(panel);
                    }
                }
            });

            // Set up the frame parameters and make visible. pack() sizes the
            // window so its *content area* matches the panel's 800x600 preferred
            // size (a true 4:3 canvas), and disabling resize keeps the aspect
            // ratio fixed for the lifetime of the game.
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(panel);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // Show the start screen first; the level only launches when the
            // player clicks "Start". "How to Play" opens the rules overlay,
            // and "Back" returns to the start screen.
            panel.setOnStart(() -> {
                panel.showStartScreen(false);
                buildLevel(panel, 1);
            });
            panel.setOnBack(() -> {
                panel.showRules(false);
                panel.showStartScreen(true);
            });
            // "Return to Menu" on the game-over and victory overlays: stop the
            // running level timer, then show the start screen. On victory the
            // player is first prompted for initials so the final score can be
            // recorded before returning.
            panel.setOnReturnToMenu(() -> {
                if (currentGameTimer != null) {
                    currentGameTimer.stop();
                }
                if (panel.isVictory()) {
                    String input = JOptionPane.showInputDialog(
                            panel, "Enter your initials (3 letters):",
                            "Victory!", JOptionPane.PLAIN_MESSAGE);
                    if (input != null && !input.trim().isEmpty()) {
                        String initials = input.trim().substring(0, Math.min(3, input.trim().length())).toUpperCase();
                        ScoreManager.addScore(initials, carriedScore);
                    }
                }
                carriedScore = 0;
                panel.showStartScreen(true);
            });
        });
    }

    // Mutable reference so the key listener can flap the current seagull
    private static SeagullSprite currentSeagull;
    // The currently running level timer (stopped when returning to the menu)
    private static Timer currentGameTimer;
    // The level number currently in play, kept in sync by buildLevel so the
    // debug shortcuts (and the victory/next-level logic) always know where the
    // player is, even after skipping levels early.
    private static int currentLevel = 1;

    /*
     * Builds and launches the specified level number. Clears the panel, sets the
     * appropriate background/ground colors and scroll speed, places sprites, and
     * starts the game timer. The hearts are re-created fresh (three per level)
     * while the fry counter is seeded with the score carried over from previous
     * levels. When a level's timer expires, a level-complete overlay is shown;
     * after the final level, a victory overlay is shown instead.
     */
    private static void buildLevel(GamePanel panel, int level) {
        panel.clearLevel();
        currentLevel = level;

        // Determine colors and sprite data based on level number
        Color skyColor;
        Color groundColor;
        String[] obstacleFiles;
        int[] obstacleX;
        int[] peopleX;
        int[] fryX;
        int[] fryY;
        int[] crowX;

        if (level == 1) {
            skyColor = Color.decode("#9adbdf");       // beach blue
            groundColor = Color.decode("#fff4ab");    // sandy yellow
            obstacleFiles = LEVEL1_OBSTACLES;
            obstacleX = SpriteLocations.OBSTACLE_X;
            peopleX = SpriteLocations.PEOPLE_X;
            fryX = SpriteLocations.FRY_X;
            fryY = SpriteLocations.FRY_Y;
            crowX = SpriteLocations.LEVEL1_CROW_X;
        } else if (level == 2) {
            skyColor = Color.decode("#b8e4f0");       // lighter blue
            groundColor = Color.decode("#2d6b3f");    // dark green
            obstacleFiles = LEVEL2_OBSTACLES;
            obstacleX = SpriteLocations.LEVEL2_OBSTACLE_X;
            peopleX = SpriteLocations.LEVEL2_PEOPLE_X;
            fryX = SpriteLocations.LEVEL2_FRY_X;
            fryY = SpriteLocations.LEVEL2_FRY_Y;
            crowX = SpriteLocations.LEVEL2_CROW_X;
        } else {
            skyColor = Color.decode("#ffc9a3");       // warm sunset peach
            groundColor = Color.decode("#b5651d");    // boardwalk wood brown
            obstacleFiles = LEVEL3_OBSTACLES;
            obstacleX = SpriteLocations.LEVEL3_OBSTACLE_X;
            peopleX = SpriteLocations.LEVEL3_PEOPLE_X;
            fryX = SpriteLocations.LEVEL3_FRY_X;
            fryY = SpriteLocations.LEVEL3_FRY_Y;
            crowX = SpriteLocations.LEVEL3_CROW_X;
        }

        // Each level scrolls faster than the previous one
        final double speed = (level >= 1 && level <= TOTAL_LEVELS)
                ? LEVEL_SPEEDS[level - 1] : DEFAULT_SPEED;
        final int durationMs = (level >= 1 && level <= TOTAL_LEVELS)
                ? LEVEL_DURATIONS_MS[level - 1] : DEFAULT_DURATION_MS;

        panel.setColors(skyColor, groundColor);

        // The seagull flies in place at x = 200 for the whole level.
        SeagullSprite seagull = new SeagullSprite("src/main/resources/seagull_frames",
                SEAGULL_X, 200);
        currentSeagull = seagull;
        panel.addSprite(seagull);
        panel.setPlayer(seagull);

        // Place obstacles
        ArrayList<PixelSprite> obstacles = new ArrayList<>();
        ArrayList<Double> obstacleWorldX = new ArrayList<>();
        for (int i = 0; i < obstacleX.length; i++) {
            String file = obstacleFiles[i % obstacleFiles.length];
            PixelSprite obstacle = new PixelSprite(file, obstacleX[i], OBSTACLE_Y);
            panel.addSprite(obstacle);
            panel.addCollider(obstacle);
            obstacles.add(obstacle);
            obstacleWorldX.add((double) obstacleX[i]);
        }

        // Place pedestrians
        ArrayList<PeopleSprite> people = new ArrayList<>();
        ArrayList<Double> peopleWorldX = new ArrayList<>();
        for (int i = 0; i < peopleX.length; i++) {
            // In level 2, two of the pedestrian spots are occupied by
            // nut-throwing squirrels instead of people (see below).
            if (isSquirrelIndex(level, i)) {
                continue;
            }
            String folder = PEOPLE_FOLDERS[i % PEOPLE_FOLDERS.length];
            String trimmed = folder.endsWith("/") ? folder.substring(0, folder.length() - 1) : folder;
            String base = trimmed.substring(trimmed.lastIndexOf('/') + 1);
            String name = base.replace("_frames", "");
            // Joe is the one pedestrian who hops: he jumps ~75px every 2 seconds
            PeopleSprite person = name.equals("joe")
                    ? new JoeSprite(folder, name, peopleX[i], PEOPLE_Y)
                    : new PeopleSprite(folder, name, peopleX[i], PEOPLE_Y);
            panel.addSprite(person);
            panel.addCollider(person);
            people.add(person);
            peopleWorldX.add((double) peopleX[i]);
        }

        // Place the level-2 squirrels at the two replaced pedestrian spots.
        // Each is a collider in its own right and, every two seconds, launches
        // an arcing nut at the gull (see SquirrelSprite / NutSprite). They are
        // scrolled with the world in the game loop below.
        ArrayList<SquirrelSprite> squirrels = new ArrayList<>();
        ArrayList<Double> squirrelWorldX = new ArrayList<>();
        if (level == 2) {
            for (int idx : LEVEL2_SQUIRREL_INDICES) {
                SquirrelSprite squirrel = new SquirrelSprite(SQUIRREL_FILE,
                        peopleX[idx], SQUIRREL_Y, panel);
                panel.addSprite(squirrel);
                panel.addCollider(squirrel);
                squirrels.add(squirrel);
                squirrelWorldX.add((double) peopleX[idx]);
            }
        }

        // Place collectible fries
        ArrayList<FrySprite> fries = new ArrayList<>();
        ArrayList<Double> fryWorldX = new ArrayList<>();
        // The heart item replaces the fry whose world-x is closest to the
        // 20-second mark of this level, so it arrives on the gull at about
        // that time (levels shorter than 20s put it at their last fry spot).
        double heartTargetX = HeartPickup.worldX(SEAGULL_X, speed, HEART_SPAWN_SECONDS);
        int heartIndex = 0;
        for (int i = 1; i < fryX.length; i++) {
            if (Math.abs(fryX[i] - heartTargetX) < Math.abs(fryX[heartIndex] - heartTargetX)) {
                heartIndex = i;
            }
        }
        for (int i = 0; i < fryX.length; i++) {
            if (i == heartIndex) {
                continue; // this fry's spot becomes the heart item
            }
            FrySprite fry = new FrySprite(FRIES_FILE, fryX[i], fryY[i]);
            panel.addSprite(fry);
            panel.addFry(fry);
            fries.add(fry);
            fryWorldX.add((double) fryX[i]);
        }
        HeartPickupSprite heartItem = new HeartPickupSprite(HEART_FILE, fryX[heartIndex], fryY[heartIndex]);
        panel.addSprite(heartItem);
        panel.addHeartPickup(heartItem);
        final double heartWorldX = fryX[heartIndex];

        // Place a fry 30px above each person's head
        // Person image top is at PEOPLE_Y - 30; fry (50px tall) bottom should
        // be 30px above that, so fry y = (PEOPLE_Y - 30) - 30 - 50
        int fryAboveHeadY = (PEOPLE_Y - 30) - 30 - 50;
        for (int i = 0; i < peopleX.length; i++) {
            FrySprite fry = new FrySprite(FRIES_FILE, peopleX[i], fryAboveHeadY);
            panel.addSprite(fry);
            panel.addFry(fry);
            fries.add(fry);
            fryWorldX.add((double) peopleX[i]);
        }

        // Place the three swooping crows at their fixed world-x positions (see
        // SpriteLocations.LEVELn_CROW_X). Each is a collider and scrolls left with
        // the world. A crow begins its dive when its screen x reaches SEAGULL_X plus
        // one descent-lead (computed inside CrowSprite from the crow's dive speed),
        // so the bottom of the swoop lines up with the gull exactly as the gull
        // arrives under it. The crowd's world-x still controls *when in the level*
        // each attack happens, spacing the three apart.
        //
        // The crow's swoop advances in GamePanel's 64ms repaint tick (its draw()
        // method), so the lead is the horizontal distance the world scrolls per
        // 64ms tick.
        double crowScrollPerDraw = speed * 64 / 1000.0;
        ArrayList<CrowSprite> crows = new ArrayList<>();
        ArrayList<Double> crowWorldX = new ArrayList<>();
        for (int i = 0; i < crowX.length; i++) {
            CrowSprite crow = new CrowSprite(CROW_FRAMES, crowX[i], SEAGULL_X, crowScrollPerDraw);
            panel.addSprite(crow);
            panel.addCollider(crow);
            crows.add(crow);
            crowWorldX.add((double) crowX[i]);
        }

        // Initialize the health display and fry counter. The hearts are rebuilt
        // fresh every level (three per level), while the fry counter is seeded
        // with the score carried over from the previous levels.
        panel.initHealth(HEART_FILE, EMPTY_HEART_FILE, HEART_COUNT);
        panel.initFryCounter(FRIES_FILE, FRY_COUNTER_MARGIN_X, FRY_COUNTER_MARGIN_Y,
                carriedScore);

        panel.requestFocusInWindow();

        // Camera state for this level
        final double[] camera = {0};
        final long[] lastTick = {System.currentTimeMillis()};

        // Continue button resets the current level
        panel.setOnContinue(() -> {
            panel.resetGame();
            seagull.reset(SEAGULL_X, 200);
            camera[0] = 0;
            lastTick[0] = System.currentTimeMillis();
        });

        // Next-level button advances to the next level. After the final level the
        // button reads "Play Again": it clears the carried-over score and
        // restarts the whole game from level 1.
        panel.setOnNextLevel(() -> {
            if (currentLevel >= TOTAL_LEVELS) {
                // Prompt for initials and save the score
                String input = JOptionPane.showInputDialog(
                        panel, "Enter your initials (3 letters):",
                        "Victory!", JOptionPane.PLAIN_MESSAGE);
                if (input != null && !input.trim().isEmpty()) {
                    String initials = input.trim().substring(0, Math.min(3, input.trim().length())).toUpperCase();
                    ScoreManager.addScore(initials, carriedScore);
                }
                carriedScore = 0;
                buildLevel(panel, 1);
            } else {
                buildLevel(panel, currentLevel + 1);
            }
        });

        // Game loop: advance the camera and shift world sprites left
        currentGameTimer = new Timer(16, e -> {
            long now = System.currentTimeMillis();
            long delta = now - lastTick[0];
            lastTick[0] = now;

            if (panel.isGameOver() || panel.isLevelComplete() || panel.isShowingStartScreen()) {
                return;
            }
            if (camera[0] >= speed * durationMs / 1000.0) {
                // Timer expired — bank this level's score, then show the level
                // complete overlay (or the victory overlay after the last level)
                carriedScore = panel.getFryCount();
                if (level >= TOTAL_LEVELS) {
                    panel.showVictory(carriedScore);
                } else {
                    panel.showLevelComplete(level, carriedScore);
                }
                ((Timer) e.getSource()).stop();
                return;
            }
            camera[0] += speed * delta / 1000.0;
            for (int i = 0; i < obstacles.size(); i++) {
                obstacles.get(i).setX(obstacleWorldX.get(i) - camera[0]);
            }
            for (int i = 0; i < people.size(); i++) {
                people.get(i).setX(peopleWorldX.get(i) - camera[0]);
            }
            for (int i = 0; i < squirrels.size(); i++) {
                squirrels.get(i).setX(squirrelWorldX.get(i) - camera[0]);
            }
            for (int i = 0; i < fries.size(); i++) {
                fries.get(i).setX(fryWorldX.get(i) - camera[0]);
            }
            heartItem.setX(heartWorldX - camera[0]);
            for (int i = 0; i < crows.size(); i++) {
                crows.get(i).setX(crowWorldX.get(i) - camera[0]);
            }
        });
        currentGameTimer.start();
    }

    /*
     * Developer shortcut bound to "N": skip straight to the next level. The
     * current level's fry count is banked into carriedScore so it carries over,
     * exactly as if the level's timer had expired. If the player is already on
     * the final level, this jumps to the victory screen instead (so there is
     * always a sensible next step).
     */
    private static void skipToNextLevel(GamePanel panel) {
        if (currentGameTimer != null) {
            currentGameTimer.stop();
        }
        carriedScore = panel.getFryCount();
        if (currentLevel >= TOTAL_LEVELS) {
            triggerVictoryEarly(panel);
            return;
        }
        buildLevel(panel, currentLevel + 1);
        panel.repaint();
    }

    /*
     * Developer shortcut bound to "E": jump to the victory screen from any
     * level. Banks the current fry count as the total score, marks the game as
     * being on the final level (so the victory overlay's "Play Again" and
     * "Return to Menu" both run the initials prompt and save the score), and
     * shows the victory overlay.
     */
    private static void triggerVictoryEarly(GamePanel panel) {
        if (currentGameTimer != null) {
            currentGameTimer.stop();
        }
        carriedScore = panel.getFryCount();
        currentLevel = TOTAL_LEVELS;
        panel.showVictory(carriedScore);
        panel.repaint();
    }

    // True if, for this level, the pedestrian at index i should be replaced by
    // a squirrel. Only level 2 substitutes pedestrians with squirrels.
    private static boolean isSquirrelIndex(int level, int i) {
        if (level != 2) {
            return false;
        }
        for (int idx : LEVEL2_SQUIRREL_INDICES) {
            if (idx == i) {
                return true;
            }
        }
        return false;
    }
}
