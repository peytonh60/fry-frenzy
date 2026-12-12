package src.main.java;

/**
 * HeartPickup class
 * The headless rules for the heart item that spawns in each level: a gull
 * that collects it either regains one heart (when below full health) or, if
 * it already has a full set, converts into a bonus of extra fries added to
 * the fry counter instead.
 *
 */

public class HeartPickup {

    // How many bonus fries a full-health gull gets instead of a heart
    public static final int BONUS_FRIES = 5;

    /*
     * Decide what collecting a heart does, based on the gull's current health.
     *
     * @param currentHealth the gull's hearts right now (0 .. max)
     * @param maxHealth     the full set of hearts for the level
     * @return true if the gull should heal (it is at 1-2, i.e. below full),
     *         false if it is full and the pickup should grant bonus fries
     */
    public static boolean shouldHeal(int currentHealth, int maxHealth) {
        return currentHealth < maxHealth;
    }

    /*
     * The world-x position for the level's heart item. The heart appears when
     * the camera has scrolled past spawnSeconds * speed, i.e. roughly at the
     * 20 second mark of the level. Its screen-x is SEAGULL_X at that moment.
     *
     * @param seagullX      the gull's fixed screen x
     * @param speed         the level's scroll speed in px per second
     * @param spawnSeconds  when in the level the heart should appear
     * @return the heart's world x
     */
    public static double worldX(double seagullX, double speed, double spawnSeconds) {
        return seagullX + speed * spawnSeconds;
    }
}
