package src.main.java;

import java.io.Serializable;

public class Score implements Serializable {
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
