package src.main.java;

/**
 * HealthState class
 * The headless life rules for the game: the player starts with a fixed
 * number of hearts, loses one per hit, and the game ends when the last
 * heart is gone. reset() restores a full set of hearts and clears the
 * game-over flag (used by the "Continue" button and level restarts).
 *
 */

public class HealthState {

    private final int maxHearts;
    private int healthCount;
    private boolean gameOver = false;

    public HealthState(int maxHearts) {
        this.maxHearts = maxHearts;
        this.healthCount = maxHearts;
    }

    /*
     * Apply one hit to the player.
     *
     * @return the index of the heart that was just emptied (the rightmost
     *         still-filled heart, matching the on-screen row), or -1 if the
     *         player had no hearts left to lose
     */
    public int loseHealth() {
        int emptied = -1;
        if (this.healthCount > 0) {
            this.healthCount--;
            emptied = this.healthCount;
        }
        if (this.healthCount <= 0) {
            this.gameOver = true;
        }
        return emptied;
    }

    /*
     * Restore one heart (a picked-up heart item). The rightmost empty heart is
     * refilled — the same heart the most recent loseHealth() emptied — so a
     * pickup undoes the most recent damage.
     *
     * @return the index of the heart that was just refilled, or -1 if the
     *         player was already at full health
     */
    public int gainHealth() {
        if (this.healthCount >= this.maxHearts) {
            return -1;
        }
        this.healthCount++;
        return this.healthCount - 1;
    }

    // Restore all hearts and clear the game-over flag
    public void reset() {
        this.gameOver = false;
        this.healthCount = this.maxHearts;
    }

    public int getHealthCount() {
        return this.healthCount;
    }

    public int getMaxHearts() {
        return this.maxHearts;
    }

    public boolean isGameOver() {
        return this.gameOver;
    }
}
