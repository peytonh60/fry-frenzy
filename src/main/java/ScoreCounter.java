package src.main.java;

/**
 * ScoreCounter class
 * The headless rules for the fry counter: the total is seeded with the
 * score carried over from previous levels (the base count), each collected
 * fry increments it, and reset() — used when a level is replayed after a
 * game over — returns the total to that base so the earlier levels' scores
 * are not lost.
 *
 */

public class ScoreCounter {

    // Score carried over from previous levels; reset returns to this base
    private final int baseCount;
    // Current number of fries collected
    private int count;

    public ScoreCounter(int baseCount) {
        this.baseCount = baseCount;
        this.count = baseCount;
    }

    // Add one to the total
    public void increment() {
        this.count++;
    }

    // Add several at once (e.g. the heart item's bonus when health is full)
    public void add(int amount) {
        this.count += amount;
    }

    // Current number of collected fries
    public int getCount() {
        return this.count;
    }

    // The carried-over base the counter resets to
    public int getBaseCount() {
        return this.baseCount;
    }

    // Return the total to the carried-over base (mid-level retry)
    public void reset() {
        this.count = this.baseCount;
    }
}
