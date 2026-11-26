package common;

/**
 * Stores one player's live result. Used by the server to keep scores
 and by the client to show the ranking table.
 Comparable lets us sort players with Collections.sort().
 */
public class PlayerScore implements Comparable<PlayerScore> {
    private final String name;
    private int wpm;
    private int accuracy;     // 0 - 100
    private int progress;     // 0 - 100 (percent of paragraph typed)
    private boolean finished;

    public PlayerScore(String name) {
        this.name = name;
    }

    // synchronized: many client threads can update scores at the same time
    public synchronized void update(int wpm, int accuracy, int progress, boolean finished) {
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.progress = progress;
        this.finished = finished;
    }

    public synchronized String getName()     { return name; }
    public synchronized int getWpm()         { return wpm; }
    public synchronized int getAccuracy()    { return accuracy; }
    public synchronized int getProgress()    { return progress; }
    public synchronized boolean isFinished() { return finished; }

    /** Ranking rule: finished players first, then more progress, then higher WPM. */
    @Override
    public synchronized int compareTo(PlayerScore other) {
        if (this.finished != other.isFinished()) {
            return this.finished ? -1 : 1;
        }
        if (this.progress != other.getProgress()) {
            return other.getProgress() - this.progress;
        }
        return other.getWpm() - this.wpm;
    }

    /** Converts to text so it can be sent over the socket: name,wpm,acc,progress,finished */
    @Override
    public synchronized String toString() {
        return name + "," + wpm + "," + accuracy + "," + progress + "," + finished;
    }

    /** Rebuilds a PlayerScore from text received from the server. */
    public static PlayerScore fromString(String text) {
        String[] p = text.split(",");
        PlayerScore s = new PlayerScore(p[0]);
        s.update(Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                 Integer.parseInt(p[3]), Boolean.parseBoolean(p[4]));
        return s;
    }
}