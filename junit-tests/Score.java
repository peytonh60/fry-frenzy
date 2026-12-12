
import java.io.Serializable;

public class Score implements Serializable {
    // Pin the UID to the value the packaged class (src.main.java.Score) originally
    // computed, so scores.dat written by that build still deserializes here in the
    // flat, package-less test directory.
    private static final long serialVersionUID = 8226437831546538293L;

    private String initials;
    private int fryCount;
    private String timestamp;

    public Score(String initials, int fryCount, String timestamp) {
        this.initials = initials;
        this.fryCount = fryCount;
        this.timestamp = timestamp;
    }

    public String getInitials() {
        return initials;
    }

    public int getFryCount() {
        return fryCount;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return initials + " | " + fryCount + " | " + timestamp;
    }
}
