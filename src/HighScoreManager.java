import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * HighScoreManager.java
 *
 * Keeps the leaderboard: the best 5 scores for each difficulty tier,
 * saved in a plain text file so the scores survive after the program closes.
 *
 * How it works:
 *   - The constructor loads the file into a list in memory (if the file exists).
 *   - addScore() adds a new entry, sorts the list (highest first), keeps only
 *     the top 5 per tier, and writes the whole list back to the file.
 *   - The file problems (missing file, unreadable file, bad lines) never crash
 *     the game: a missing file just means "no scores yet".
 */
public class HighScoreManager {

    /** How many scores are kept for each difficulty. */
    public static final int MAX_ENTRIES_PER_TIER = 5;

    private final String filePath;
    private final List<ScoreEntry> entries = new ArrayList<ScoreEntry>();

    public HighScoreManager(String filePath) {
        this.filePath = filePath;
        load();
    }

    /**
     * Adds a score to the leaderboard and saves the file.
     *
     * @return true if the score is good enough to be on the leaderboard,
     *         false if five better scores already exist for that difficulty
     */
    public boolean addScore(String playerName, Difficulty difficulty, int score) {
        ScoreEntry newEntry = new ScoreEntry(playerName, difficulty, score);
        entries.add(newEntry);
        sortAndTrim();
        save();
        return entries.contains(newEntry);
    }

    /** The best scores for one difficulty, highest first (a copy of the list). */
    public List<ScoreEntry> getTopScores(Difficulty difficulty) {
        List<ScoreEntry> result = new ArrayList<ScoreEntry>();
        for (ScoreEntry entry : entries) {
            if (entry.getDifficulty() == difficulty) {
                result.add(entry);
            }
        }
        return result;
    }

    /**
     * Sorts all entries by score (highest first), then removes everything
     * beyond the top 5 of each difficulty. Collections.sort is "stable", so
     * when two scores are equal the older one stays above the newer one.
     */
    private void sortAndTrim() {
        Collections.sort(entries, (a, b) -> Integer.compare(b.getScore(), a.getScore()));

        Map<Difficulty, Integer> keptPerTier = new EnumMap<Difficulty, Integer>(Difficulty.class);
        List<ScoreEntry> trimmed = new ArrayList<ScoreEntry>();
        for (ScoreEntry entry : entries) {
            int kept = keptPerTier.getOrDefault(entry.getDifficulty(), 0);
            if (kept < MAX_ENTRIES_PER_TIER) {
                trimmed.add(entry);
                keptPerTier.put(entry.getDifficulty(), kept + 1);
            }
        }
        entries.clear();
        entries.addAll(trimmed);
    }

    /** Reads the file. A missing file is normal on the very first run. */
    private void load() {
        // try-with-resources closes the reader automatically, even after an error.
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                ScoreEntry entry = ScoreEntry.fromFileLine(line);
                if (entry != null) {          // skip damaged lines
                    entries.add(entry);
                }
            }
        } catch (IOException e) {
            // No file yet (first run) or file unreadable: start with an empty board.
        }
        sortAndTrim();
    }

    /** Writes every entry to the file, one per line. */
    private void save() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (ScoreEntry entry : entries) {
                writer.println(entry.toFileLine());
            }
        } catch (IOException e) {
            System.err.println("Warning: could not save high scores to " + filePath
                    + " (" + e.getMessage() + ")");
        }
    }
}
