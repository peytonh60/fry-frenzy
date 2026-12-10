package src.main.java;

/**
 * SpriteLocations class
 * A single home for the hand-authored, fixed world coordinates of every sprite
 * in the level. Because nothing here is generated at runtime, the exact same
 * layout of obstacles, pedestrians, and collectible fries appears on every
 * playthrough. To move a sprite on the map, edit its value in the matching
 * array below (the arrays are read by index in Main's level builder).
 *
 * Units are world pixels. x grows to the right (the camera scrolls past these);
 * y is the screen-space top of the sprite, so smaller y is higher in the sky and
 * the ground line sits at y = 550.
 *
 * @author Purdue CS
 * @version December 10, 2026
 */

public final class SpriteLocations {

    // Prevent instantiation; this class only holds constant data.
    private SpriteLocations() {
    }

    // Hand-placed obstacle world-x positions. Spacing varies so the row reads
    // organically rather than like a metronome. The obstacle image (and so its
    // size) is chosen by cycling LEVEL1_FILES by index in Main.
    public static final int[] OBSTACLE_X = {520, 1060, 1600, 2140, 2720, 3260, 3800, 4340};

    // Hand-placed pedestrian world-x positions, kept in the gaps between
    // obstacles so they never pile onto a collider. All stand on the ground.
    public static final int[] PEOPLE_X = {260, 800, 1340, 1900, 2460, 3020, 3560, 4100, 4600};

    /*
     * Fries are placed by hand at a fixed (x, y); FRY_X[i]/FRY_Y[i] is one fry.
     * The y of every fry is kept in the sky band [80, 190]: because the tallest
     * obstacle (a large one, scaled 1.75x) tops out around y = 258 and people top
     * out around y = 430, a fry whose bottom (y + 50 <= 240) stays above 258 can
     * never overlap an obstacle or a person at any x, and is never below the
     * ground (y = 550). The varying heights form a gentle wave so the trail looks
     * natural. Add or remove pairs together to change the count.
     */
    public static final int[] FRY_X = {60, 260, 540, 820, 1120, 1420, 1740, 2040,
            2360, 2660, 2980, 3300, 3620, 3920, 4240, 4520};
    public static final int[] FRY_Y = {150, 110, 170, 100, 150, 120, 185, 130,
            95, 165, 120, 175, 105, 150, 120, 160};

    // ── Level 2 ──────────────────────────────────────────────────────────────
    // A park-themed level: benches replace palm trees, trees replace lighthouses
    // and umbrellas, and the fries follow a different trail through the sky.

    public static final int[] LEVEL2_OBSTACLE_X = {480, 1000, 1560, 2100, 2680, 3200, 3780, 4300};

    public static final int[] LEVEL2_PEOPLE_X = {300, 760, 1300, 1860, 2400, 2960, 3500, 4060, 4540};

    public static final int[] LEVEL2_FRY_X = {120, 380, 640, 920, 1200, 1500, 1800, 2120,
            2440, 2760, 3060, 3380, 3700, 3980, 4300, 4580};
    public static final int[] LEVEL2_FRY_Y = {120, 160, 100, 145, 170, 110, 155, 95,
            140, 180, 105, 150, 130, 165, 115, 140};

    // ── Level 3 ──────────────────────────────────────────────────────────────
    // A sunset boardwalk finale: every obstacle type appears, the fries trail
    // is a little longer, and the level scrolls the fastest of the three.

    public static final int[] LEVEL3_OBSTACLE_X = {500, 1040, 1580, 2120, 2700, 3240, 3820, 4360};

    public static final int[] LEVEL3_PEOPLE_X = {240, 720, 1280, 1820, 2380, 2940, 3480, 4020, 4560};

    public static final int[] LEVEL3_FRY_X = {80, 340, 600, 880, 1160, 1460, 1760, 2080,
            2400, 2720, 3020, 3340, 3660, 3960, 4280, 4560, 4860};
    public static final int[] LEVEL3_FRY_Y = {130, 170, 105, 150, 180, 110, 160, 95,
            145, 175, 100, 155, 125, 165, 115, 140, 90};

    // ── Crows ────────────────────────────────────────────────────────────────
    // The first two levels have three swooping crows; the final level adds a
    // fourth for extra pressure. CROW_X are world-x positions spread
    // across the level so the crows arrive above the gull at different times,
    // spacing the three attacks apart. The exact dive moment (one descent-lead
    // ahead of the gull, so the swoop bottoms out right as the gull passes under
    // it) is computed inside CrowSprite from the crow's dive speed, not set here.
    // Crow y is self-animated inside CrowSprite and is not set here.
    public static final int[] LEVEL1_CROW_X = {900, 2340, 3900};

    public static final int[] LEVEL2_CROW_X = {700, 2280, 3840};

    public static final int[] LEVEL3_CROW_X = {560, 2000, 3500, 4700};
}
