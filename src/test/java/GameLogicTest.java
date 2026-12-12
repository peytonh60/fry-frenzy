package src.test.java;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import src.main.java.CrowSwoop;
import src.main.java.HealthState;
import src.main.java.PlayerPhysics;
import src.main.java.Score;
import src.main.java.ScoreCounter;
import src.main.java.ScoreManager;

/**
 * JUnit tests for the headless game-logic rules (no window required).
 *
 * Seven tests exercise the extracted rule classes
 * ({@link PlayerPhysics}, {@link HealthState}, {@link ScoreCounter},
 * {@link CrowSwoop}); three tests exercise the scoreboard via
 * {@link ScoreManager}. The scoreboard tests back up and restore the real
 * scores.dat so the project's data is left unchanged.
 */

class GameLogicTest {

    private static final Path SCORES_FILE = Path.of("scores.dat");
    private static byte[] scoresBackup;

    @BeforeAll
    static void backUpScores() throws Exception {
        scoresBackup = Files.readAllBytes(SCORES_FILE);
    }

    @AfterAll
    static void restoreScoresFile() throws Exception {
        Files.write(SCORES_FILE, scoresBackup);
        ScoreManager.reloadScores();
    }

    // Restore the on-disk scores to the backed-up state and reload them in memory
    private static void resetScoresToBackup() throws Exception {
        Files.write(SCORES_FILE, scoresBackup);
        ScoreManager.reloadScores();
    }

    // ── Player physics ───────────────────────────────────────────────────────

    @Test
    void flapCreatesAnUpwardArcThatGravityReverses() {
        PlayerPhysics p = new PlayerPhysics(200);
        p.flap();

        // The first tick moves the gull upward (y decreases)
        p.tick(-100000, 100000);
        double afterFlap = p.getY();
        assertTrue(afterFlap < 200, "flap should launch the gull upward");

        // Keep ticking until the gull has fallen back down past its start line
        double apex = afterFlap;
        boolean roseAboveStart = false;
        for (int i = 0; i < 200; i++) {
            p.tick(-100000, 100000);
            apex = Math.min(apex, p.getY());
            if (p.getY() > 200) {
                roseAboveStart = true;
                break;
            }
        }
        assertTrue(apex < 200, "the arc should peak above the starting height");
        assertTrue(roseAboveStart, "gravity should carry the gull back down past its start");
    }

    @Test
    void fallingSpeedCapsAtTerminal() {
        PlayerPhysics p = new PlayerPhysics(0);
        // Large bounds so the ceiling/floor clamps never interfere
        for (int i = 0; i < 100; i++) {
            p.tick(-1_000_000, 1_000_000);
        }
        double before = p.getY();
        p.tick(-1_000_000, 1_000_000);
        double after = p.getY();

        assertEquals(PlayerPhysics.MAX_FALL_SPEED, p.getVelocityY(),
                "downward speed should cap at terminal velocity");
        assertEquals(PlayerPhysics.MAX_FALL_SPEED, after - before,
                "once capped, the gull should fall exactly one terminal speed per tick");
    }

    @Test
    void seagullRestsOnFloorAndCannotFallThrough() {
        double floor = 465;
        PlayerPhysics p = new PlayerPhysics(200);
        for (int i = 0; i < 50; i++) {
            p.tick(-50, floor);
        }
        assertEquals(floor, p.getY(), "the gull should come to rest exactly on the floor");
        assertEquals(0.0, p.getVelocityY(), "a resting gull should have no downward velocity");
    }

    // ── Health ───────────────────────────────────────────────────────────────

    @Test
    void losingAllHeartsTriggersGameOver() {
        HealthState h = new HealthState(3);

        // The rightmost still-filled heart is emptied on each hit
        assertEquals(2, h.loseHealth());
        assertEquals(1, h.loseHealth());
        assertEquals(0, h.loseHealth());
        assertTrue(h.isGameOver(), "game over should trigger when the last heart is lost");
        assertEquals(0, h.getHealthCount());

        // A hit with no hearts left empties nothing
        assertEquals(-1, h.loseHealth());
    }

    @Test
    void healthResetRestoresFullLivesAndClearsGameOver() {
        HealthState h = new HealthState(3);
        h.loseHealth();
        h.loseHealth();
        h.loseHealth();
        assertTrue(h.isGameOver());

        h.reset();
        assertEquals(3, h.getHealthCount(), "reset should restore all hearts");
        assertFalse(h.isGameOver(), "reset should clear the game-over flag");
    }

    // ── Score counter ────────────────────────────────────────────────────────

    @Test
    void scoreCounterResetsToCarriedOverBase() {
        // 10 fries carried over from the previous levels
        ScoreCounter c = new ScoreCounter(10);
        c.increment();
        c.increment();
        assertEquals(12, c.getCount());

        // A mid-level retry returns to the carried-over base, not zero
        c.reset();
        assertEquals(10, c.getCount(), "reset should keep the carried-over base score");
        assertEquals(10, c.getBaseCount());
    }

    // ── Crow swoop ───────────────────────────────────────────────────────────

    @Test
    void crowWaitsAboveScreenThenDivesToFloorAndExits() {
        // Level 1 scroll speed: 150 px/s over a 64ms tick = 9.6 px per draw
        double scroll = 150.0 * 64 / 1000.0;
        CrowSwoop c = new CrowSwoop(200, scroll);
        double triggerX = c.getTriggerX();
        assertTrue(triggerX > 200, "the dive should begin a descent-lead ahead of the gull");

        // While far from the trigger the crow waits hidden above the top edge
        c.tick(1000);
        assertFalse(c.hasStarted(), "the crow should not dive until it reaches the trigger x");
        assertEquals(CrowSwoop.ENTER_Y, c.getY());

        // Scroll the crow left until it triggers, then follows the full swoop
        double screenX = 1000;
        double maxY = CrowSwoop.ENTER_Y;
        boolean finished = false;
        for (int i = 0; i < 400 && !finished; i++) {
            screenX -= scroll;
            c.tick(screenX);
            if (c.hasStarted() && !c.isFinished()) {
                maxY = Math.max(maxY, c.getY());
            }
            finished = c.isFinished();
        }
        assertTrue(finished, "the crow should finish its swoop and fly away");
        assertEquals(CrowSwoop.DIVE_FLOOR, maxY, 1e-6,
                "the swoop should bottom out at the dive floor");
        assertEquals(CrowSwoop.ENTER_Y, c.getY(), 1e-6,
                "after finishing the crow should be back above the top edge");
    }

    // ── Scoreboard (three tests) ─────────────────────────────────────────────

    @Test
    void scoresAreStillThereAfterRestart() throws Exception {
        resetScoresToBackup();
        ScoreManager.addScore("ZZT", 999);
        ScoreManager.reloadScores(); // simulate the app restarting and reloading from disk

        List<Score> top = ScoreManager.getTopScores();
        assertTrue(top.stream().anyMatch(s ->
                s.getInitials().equals("ZZT") && s.getFryCount() == 999),
                "the score should still be present after a restart");
    }

    @Test
    void topScoresAreSortedDescendingAndLimitedToFive() throws Exception {
        resetScoresToBackup();
        // Six new initials with scores well above any existing entry
        String[] initials = {"AAA", "BBB", "CCC", "DDD", "EEE", "FFF"};
        int[] scores = {70, 71, 72, 73, 74, 75};
        for (int i = 0; i < initials.length; i++) {
            ScoreManager.addScore(initials[i], scores[i]);
        }

        List<Score> top = ScoreManager.getTopScores();
        assertEquals(5, top.size(), "the scoreboard should show at most five entries");
        for (int i = 0; i < top.size() - 1; i++) {
            assertTrue(top.get(i).getFryCount() > top.get(i + 1).getFryCount(),
                    "scores should be sorted from highest to lowest");
        }
        // The top five of 70..75 are 75,74,73,72,71; the 6th (70) is excluded
        assertEquals(75, top.get(0).getFryCount());
        assertEquals(71, top.get(4).getFryCount());
        assertFalse(top.stream().anyMatch(s -> s.getFryCount() == 70),
                "the sixth-highest score should not make the top five");
    }

    @Test
    void onlyBestScoreIsKeptPerInitials() throws Exception {
        resetScoresToBackup();
        // "VN" currently holds 45. A lower score must not replace it
        ScoreManager.addScore("VN", 10);
        ScoreManager.addScore("vn", 20); // initials are case-insensitive
        List<Score> top = ScoreManager.getTopScores();
        long vnCount = top.stream().filter(s -> s.getInitials().equalsIgnoreCase("VN")).count();
        assertEquals(1, vnCount, "there should be exactly one entry per initials");
        assertEquals(45, top.stream().filter(s -> s.getInitials().equalsIgnoreCase("VN"))
                .findFirst().orElseThrow().getFryCount(),
                "a lower score should not displace the existing best");

        // A higher score replaces it, and still leaves exactly one entry
        ScoreManager.addScore("VN", 100);
        top = ScoreManager.getTopScores();
        vnCount = top.stream().filter(s -> s.getInitials().equalsIgnoreCase("VN")).count();
        assertEquals(1, vnCount);
        assertEquals(100, top.stream().filter(s -> s.getInitials().equalsIgnoreCase("VN"))
                .findFirst().orElseThrow().getFryCount(),
                "a higher score should replace the existing best");
    }
}
