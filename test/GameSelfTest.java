import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * GameSelfTest.java
 *
 * A small test program that needs no libraries (no JUnit). It checks the
 * rules that the game depends on, using thousands of generated questions:
 *
 *   - Every question follows its difficulty tier (allowed operators, number ranges)
 *   - Subtraction is never negative, division is always exact
 *   - Operator and Question calculate correctly and reject bad input
 *   - Score-file lines are read and written correctly, and damaged lines are skipped
 *   - The leaderboard keeps only the top 5, sorted, saved to disk, per tier
 *
 * Run it with run-tests.sh / run-tests.bat, or by hand (see README.md).
 * It prints FAIL lines for any problem and exits with code 1 if anything failed.
 */
public class GameSelfTest {

    private static int checks = 0;
    private static int failures = 0;

    private static void check(String description, boolean condition) {
        checks++;
        if (!condition) {
            failures++;
            System.out.println("FAIL: " + description);
        }
    }

    public static void main(String[] args) throws IOException {
        testOperator();
        testQuestion();
        testGeneratorRules();
        testScoreEntry();
        testHighScoreManager();
        testDamagedScoreFile();

        System.out.println(checks + " checks run, " + failures + " failed.");
        System.exit(failures == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------

    private static void testOperator() {
        check("7 + 5 = 12", Operator.ADD.apply(7, 5) == 12);
        check("7 - 5 = 2", Operator.SUBTRACT.apply(7, 5) == 2);
        check("7 x 5 = 35", Operator.MULTIPLY.apply(7, 5) == 35);
        check("35 / 5 = 7", Operator.DIVIDE.apply(35, 5) == 7);

        boolean zeroRejected = false;
        try {
            Operator.DIVIDE.apply(5, 0);
        } catch (ArithmeticException e) {
            zeroRejected = true;
        }
        check("division by zero is rejected", zeroRejected);

        boolean remainderRejected = false;
        try {
            Operator.DIVIDE.apply(7, 2);
        } catch (IllegalArgumentException e) {
            remainderRejected = true;
        }
        check("division with a remainder is rejected", remainderRejected);
    }

    private static void testQuestion() {
        Question q = new Question(12, Operator.MULTIPLY, 7);
        check("question text", q.getText().equals("12 x 7 = ?"));
        check("question answer", q.getAnswer() == 84);
        check("correct answer accepted", q.isCorrect(84));
        check("wrong answer rejected", !q.isCorrect(83));
    }

    private static void testGeneratorRules() {
        QuestionGenerator generator = new QuestionGenerator(new Random(42));

        for (Difficulty tier : Difficulty.values()) {
            boolean operatorAllowed = true;
            boolean answerNotNegative = true;
            boolean addSubInRange = true;
            boolean multiplyInRange = true;
            boolean divisionExact = true;
            Set<Operator> seen = EnumSet.noneOf(Operator.class);

            for (int i = 0; i < 5000; i++) {
                Question q = generator.generate(tier);
                Operator op = q.getOperator();
                int a = q.getFirstNumber();
                int b = q.getSecondNumber();
                seen.add(op);

                if (!tier.getAllowedOperators().contains(op)) {
                    operatorAllowed = false;
                }
                if (q.getAnswer() < 0) {
                    answerNotNegative = false;
                }
                switch (op) {
                    case ADD:
                    case SUBTRACT:
                        if (a < 1 || a > tier.getMaxNumber() || b < 1 || b > tier.getMaxNumber()) {
                            addSubInRange = false;
                        }
                        break;
                    case MULTIPLY:
                        if (a < 2 || a > tier.getMaxFactor() || b < 2 || b > tier.getMaxFactor()) {
                            multiplyInRange = false;
                        }
                        break;
                    case DIVIDE:
                        if (b < 2 || b > tier.getMaxFactor() || a % b != 0
                                || q.getAnswer() * b != a
                                || q.getAnswer() < 2 || q.getAnswer() > tier.getMaxFactor()) {
                            divisionExact = false;
                        }
                        break;
                }
            }

            check(tier + ": only allowed operators appear", operatorAllowed);
            check(tier + ": every allowed operator appears", seen.containsAll(tier.getAllowedOperators()));
            check(tier + ": answers are never negative", answerNotNegative);
            check(tier + ": + and - numbers within range", addSubInRange);
            check(tier + ": x numbers within range", multiplyInRange);
            check(tier + ": division is exact and within range", divisionExact);
        }
    }

    private static void testScoreEntry() {
        ScoreEntry entry = new ScoreEntry("Asha", Difficulty.HARD, 240);
        check("entry to file line", entry.toFileLine().equals("HARD,Asha,240"));

        ScoreEntry parsed = ScoreEntry.fromFileLine("MEDIUM,Ravi,120");
        check("valid line is parsed", parsed != null
                && parsed.getDifficulty() == Difficulty.MEDIUM
                && parsed.getPlayerName().equals("Ravi")
                && parsed.getScore() == 120);

        check("too few fields -> null", ScoreEntry.fromFileLine("EASY,Bob") == null);
        check("too many fields -> null", ScoreEntry.fromFileLine("EASY,Bob,5,9") == null);
        check("unknown difficulty -> null", ScoreEntry.fromFileLine("EXPERT,Bob,50") == null);
        check("score not a number -> null", ScoreEntry.fromFileLine("EASY,Bob,fifty") == null);
        check("negative score -> null", ScoreEntry.fromFileLine("EASY,Bob,-5") == null);
        check("empty line -> null", ScoreEntry.fromFileLine("") == null);
        check("null line -> null", ScoreEntry.fromFileLine(null) == null);

        check("comma removed from name", ScoreEntry.cleanName("A,B").equals("A B"));
        check("blank name -> Player", ScoreEntry.cleanName("   ").equals("Player"));
        check("null name -> Player", ScoreEntry.cleanName(null).equals("Player"));
        check("long name is cut to 15 characters",
                ScoreEntry.cleanName("ABCDEFGHIJKLMNOPQRST").length() == 15);
    }

    private static void testHighScoreManager() throws IOException {
        File file = File.createTempFile("quiz-scores", ".txt");
        file.deleteOnExit();

        HighScoreManager manager = new HighScoreManager(file.getPath());
        check("new board is empty", manager.getTopScores(Difficulty.EASY).isEmpty());

        int[] scores = {50, 90, 30, 70, 100, 10, 80};
        for (int s : scores) {
            manager.addScore("P" + s, Difficulty.EASY, s);
        }
        List<ScoreEntry> top = manager.getTopScores(Difficulty.EASY);
        check("only 5 scores kept", top.size() == 5);
        check("scores sorted highest first",
                top.get(0).getScore() == 100 && top.get(1).getScore() == 90
                        && top.get(2).getScore() == 80 && top.get(3).getScore() == 70
                        && top.get(4).getScore() == 50);

        check("too-low score does not make the board", !manager.addScore("Low", Difficulty.EASY, 5));
        check("good score makes the board", manager.addScore("Mid", Difficulty.EASY, 60));

        manager.addScore("Hardy", Difficulty.HARD, 200);
        check("tiers are separate",
                manager.getTopScores(Difficulty.EASY).size() == 5
                        && manager.getTopScores(Difficulty.HARD).size() == 1
                        && manager.getTopScores(Difficulty.MEDIUM).isEmpty());

        HighScoreManager reloaded = new HighScoreManager(file.getPath());
        check("scores survive a reload from the file",
                reloaded.getTopScores(Difficulty.EASY).size() == 5
                        && reloaded.getTopScores(Difficulty.EASY).get(0).getScore() == 100
                        && reloaded.getTopScores(Difficulty.HARD).get(0).getPlayerName().equals("Hardy"));
    }

    private static void testDamagedScoreFile() throws IOException {
        File file = File.createTempFile("quiz-damaged", ".txt");
        file.deleteOnExit();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("this is not a score\n");
            writer.write("EASY,Good,40\n");
            writer.write("HARD,Broken,abc\n");
            writer.write("\n");
        }
        HighScoreManager manager = new HighScoreManager(file.getPath());
        check("damaged lines are skipped, good line kept",
                manager.getTopScores(Difficulty.EASY).size() == 1
                        && manager.getTopScores(Difficulty.HARD).isEmpty());

        HighScoreManager missing = new HighScoreManager(file.getPath() + ".does-not-exist");
        check("missing file gives an empty board", missing.getTopScores(Difficulty.EASY).isEmpty());
    }
}
