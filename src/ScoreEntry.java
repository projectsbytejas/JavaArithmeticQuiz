/**
 * ScoreEntry.java
 *
 * One line on the leaderboard: who scored how much on which difficulty.
 *
 * This class also knows how to turn itself into one line of text for the
 * high-score file and how to read such a line back. File format:
 *
 *      DIFFICULTY,name,score          e.g.   HARD,Asha,240
 *
 * Because the comma separates the fields, a player name must never contain a
 * comma. cleanName() takes care of that (and of empty or very long names).
 */
public class ScoreEntry {

    private static final String SEPARATOR = ",";
    private static final int MAX_NAME_LENGTH = 15;
    private static final String DEFAULT_NAME = "Player";

    private final String playerName;
    private final Difficulty difficulty;
    private final int score;

    public ScoreEntry(String playerName, Difficulty difficulty, int score) {
        this.playerName = cleanName(playerName);
        this.difficulty = difficulty;
        this.score = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getScore() {
        return score;
    }

    /**
     * Makes a name safe to store: no commas, no leading/trailing spaces,
     * at most 15 characters, and "Player" if nothing useful was typed.
     */
    public static String cleanName(String rawName) {
        if (rawName == null) {
            return DEFAULT_NAME;
        }
        String name = rawName.replace(SEPARATOR, " ").trim();
        if (name.isEmpty()) {
            return DEFAULT_NAME;
        }
        if (name.length() > MAX_NAME_LENGTH) {
            name = name.substring(0, MAX_NAME_LENGTH).trim();
        }
        return name;
    }

    /** The text written to the high-score file, e.g. "HARD,Asha,240". */
    public String toFileLine() {
        return difficulty.name() + SEPARATOR + playerName + SEPARATOR + score;
    }

    /**
     * Reads one line of the high-score file.
     *
     * @return the entry, or null if the line is damaged (wrong number of
     *         fields, unknown difficulty, score that is not a number...).
     *         The caller simply skips null lines, so one bad line in the
     *         file cannot crash the game.
     */
    public static ScoreEntry fromFileLine(String line) {
        if (line == null) {
            return null;
        }
        String[] parts = line.split(SEPARATOR);
        if (parts.length != 3) {
            return null;
        }
        try {
            Difficulty difficulty = Difficulty.valueOf(parts[0].trim());
            int score = Integer.parseInt(parts[2].trim());
            if (score < 0) {
                return null;
            }
            return new ScoreEntry(parts[1], difficulty, score);
        } catch (IllegalArgumentException e) {
            // Difficulty.valueOf throws IllegalArgumentException for an unknown
            // name, and NumberFormatException (parseInt) is a subclass of
            // IllegalArgumentException, so this one catch handles both problems.
            return null;
        }
    }
}
