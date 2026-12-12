
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ScoreManager {
    private static final String SCORES_FILE = "scores.dat";
    private static List<Score> scores = new ArrayList<>();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        loadScores();
    }

    @SuppressWarnings("unchecked")
    private static void loadScores() {
        File file = new File(SCORES_FILE);
        if (!file.exists()) {
            scores = new ArrayList<>();
            return;
        }

        // This copy lives in a flat, package-less test directory, but scores.dat was
        // serialized by the packaged build whose class was named src.main.java.Score.
        // Remap that legacy name to the local default-package Score so deserializing
        // the real data keeps working (mirrors the original behavior).
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file)) {
            @Override
            protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
                if ("src.main.java.Score".equals(desc.getName())) {
                    return Score.class;
                }
                return super.resolveClass(desc);
            }
        }) {
            scores = (List<Score>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Error loading scores: " + e.getMessage());
            scores = new ArrayList<>();
        }
    }

    /*
     * Re-read the scores from disk. When the app restarts, the in-memory list
     * is repopulated this way (the static block on first class load does the
     * same), so calling this after a save mirrors a full program restart.
     */
    public static void reloadScores() {
        loadScores();
    }

    public static void saveScores() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORES_FILE))) {
            oos.writeObject(scores);
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    public static void addScore(String initials, int fryCount) {
        String timestamp = LocalDateTime.now().format(formatter);
        
        boolean found = false;
        for (int i = 0; i < scores.size(); i++) {
            Score s = scores.get(i);
            if (s.getInitials().equalsIgnoreCase(initials)) {
                if (fryCount > s.getFryCount()) {
                    scores.set(i, new Score(initials, fryCount, timestamp));
                }
                found = true;
                break;
            }
        }

        if (!found) {
            scores.add(new Score(initials, fryCount, timestamp));
        }

        saveScores();
    }

    public static List<Score> getTopScores() {
        return scores.stream()
                .sorted(Comparator.comparingInt(Score::getFryCount).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }
}
