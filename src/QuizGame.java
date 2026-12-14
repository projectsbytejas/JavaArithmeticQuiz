import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * QuizGame.java
 *
 * Runs ONE round of the quiz: asks the questions, checks the answers, keeps
 * the score, shows a summary and saves the result to the leaderboard.
 *
 * This class does the playing. It does not decide WHICH questions to ask
 * (QuestionGenerator), what the tier rules are (Difficulty) or how scores are
 * stored (HighScoreManager). Splitting the work like this means each class has
 * one job and can be explained (and tested) on its own.
 *
 * Scoring rules:
 *   - A correct answer earns the tier's base points (Easy 10, Medium 20, Hard 30).
 *   - From the 3rd correct answer IN A ROW, each correct answer earns 50% extra.
 *   - A wrong answer (or a too-slow one) earns nothing and resets the streak.
 */
public class QuizGame {
        private static class Mistake {
        private final Question question;
        private final int playerAnswer;
        private final boolean tooSlow;

        public Mistake(Question question, int playerAnswer, boolean tooSlow) {
            this.question = question;
            this.playerAnswer = playerAnswer;
            this.tooSlow = tooSlow;
        }
    }

    /** How many correct answers in a row are needed before the bonus starts. */
    private static final int STREAK_BONUS_THRESHOLD = 3;

    /** How many times we try again if the generator repeats a question. */
    private static final int MAX_DUPLICATE_RETRIES = 20;

    // The Scanner is created ONCE in Main and shared. Creating a second Scanner
    // on System.in is a classic bug: the first one may already have read ahead
    // and swallowed input that the second one then never sees.
    private final Scanner scanner;
    private final QuestionGenerator generator;
    private final HighScoreManager highScores;

    public QuizGame(Scanner scanner, QuestionGenerator generator, HighScoreManager highScores) {
        this.scanner = scanner;
        this.generator = generator;
        this.highScores = highScores;
    }

    /** Plays one full round at the chosen difficulty. */
    public void play(Difficulty difficulty, String playerName) {
        int totalQuestions = difficulty.getQuestionCount();
        int score = 0;
        int correctCount = 0;
        int answeredCount = 0;
        int streak = 0;
        int bestStreak = 0;
        boolean completed = true;               // becomes false if the player quits early
        Set<String> askedQuestions = new HashSet<String>();
        List<Mistake> mistakes = new ArrayList<Mistake>();

        System.out.println();
        System.out.println("=== " + difficulty.getLabel() + " round: " + totalQuestions + " questions ===");
        if (difficulty.hasTimeLimit()) {
            System.out.println("You have " + difficulty.getTimeLimitSeconds() + " seconds for each question.");
        }

        for (int number = 1; number <= totalQuestions; number++) {
            Question question = nextUniqueQuestion(difficulty, askedQuestions);

            System.out.println();
            System.out.println("Question " + number + " of " + totalQuestions
                    + "   [Score: " + score + " | Streak: " + streak + "]");
            System.out.println("    " + question.getText());

            long startMillis = System.currentTimeMillis();
            Integer playerAnswer = readAnswer();          // null means "quit"
            double secondsTaken = (System.currentTimeMillis() - startMillis) / 1000.0;

            if (playerAnswer == null) {
                completed = false;
                break;
            }

            answeredCount++;
            boolean tooSlow = difficulty.hasTimeLimit()
                    && secondsTaken > difficulty.getTimeLimitSeconds();

            if (tooSlow) {
                mistakes.add(new Mistake(question, playerAnswer, true));
                streak = 0;
                System.out.printf("Too slow! You took %.1f s (limit %d s). The answer was %d.%n",
                        secondsTaken, difficulty.getTimeLimitSeconds(), question.getAnswer());
            } else if (question.isCorrect(playerAnswer)) {
                streak++;
                correctCount++;
                if (streak > bestStreak) {
                    bestStreak = streak;
                }
                int points = difficulty.getPointsPerQuestion();
                int bonus = (streak >= STREAK_BONUS_THRESHOLD) ? points / 2 : 0;
                score += points + bonus;

                String message = "Correct! +" + points + " points";
                if (bonus > 0) {
                    message += " + " + bonus + " streak bonus";
                }
                System.out.println(message);
            } else {
                mistakes.add(new Mistake(question, playerAnswer, false));
                streak = 0;
                System.out.println("Wrong. The correct answer was " + question.getAnswer() + ".");
            }
        }

        printMistakeReview(mistakes);
        printSummary(difficulty, score, correctCount, answeredCount, bestStreak);
        saveResult(playerName, difficulty, score, completed);
    }

    /**
     * Gets a question that has not been asked yet in this round. We remember
     * the text of every asked question in a HashSet (which cannot hold
     * duplicates) and ask the generator again if it repeats one. The retry
     * limit avoids an endless loop if a tier ever has very few possible questions.
     */
    private Question nextUniqueQuestion(Difficulty difficulty, Set<String> askedQuestions) {
        Question question = generator.generate(difficulty);
        int retries = 0;
        while (askedQuestions.contains(question.getText()) && retries < MAX_DUPLICATE_RETRIES) {
            question = generator.generate(difficulty);
            retries++;
        }
        askedQuestions.add(question.getText());
        return question;
    }

    /**
     * Reads the player's answer and keeps asking until it is a whole number.
     * Typing text such as "abc" shows a message instead of crashing the program
     * (without this, parseInt would throw a NumberFormatException).
     *
     * @return the answer, or null if the player typed q or the input ended
     */
    private Integer readAnswer() {
        while (true) {
            System.out.print("Your answer (q to quit): ");
            if (!scanner.hasNextLine()) {
                return null;                          // input stream closed
            }
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("q")) {
                return null;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  Please type a whole number (or q to quit).");
            }
        }
    }

    private void printSummary(Difficulty difficulty, int score, int correctCount,
                              int answeredCount, int bestStreak) {
        int accuracy = (answeredCount > 0) ? (correctCount * 100 / answeredCount) : 0;

        System.out.println();
        System.out.println("---------- Round summary ----------");
        System.out.println("Difficulty     : " + difficulty.getLabel());
        System.out.println("Correct        : " + correctCount + " / " + answeredCount);
        System.out.println("Accuracy       : " + accuracy + "%");
        System.out.println("Best streak    : " + bestStreak);
        System.out.println("Final score    : " + score);
        System.out.println(ratingFor(accuracy));
        System.out.println("-----------------------------------");
    }

    private String ratingFor(int accuracy) {
        if (accuracy >= 90) {
            return "Excellent work!";
        } else if (accuracy >= 70) {
            return "Good job!";
        } else if (accuracy >= 50) {
            return "Not bad - keep practising!";
        } else {
            return "Don't give up, try again!";
        }
    }

    /** Only finished rounds with a score above zero go on the leaderboard. */
    private void saveResult(String playerName, Difficulty difficulty, int score, boolean completed) {
        if (!completed) {
            System.out.println("Round ended early, so the score was not saved.");
        } else if (score > 0) {
            boolean madeBoard = highScores.addScore(playerName, difficulty, score);
            if (madeBoard) {
                System.out.println("You made the " + difficulty.getLabel() + " leaderboard!");
            } else {
                System.out.println("Not enough for the " + difficulty.getLabel()
                        + " top " + HighScoreManager.MAX_ENTRIES_PER_TIER + " this time.");
            }
        }
    }
        private void printMistakeReview(List<Mistake> mistakes) {
        System.out.println();
        System.out.println("========== MISTAKE REVIEW ==========");

        if (mistakes.isEmpty()) {
            System.out.println("Amazing! You got every question correct!");
            System.out.println("Nothing to review.");
        } else {
            for (int i = 0; i < mistakes.size(); i++) {
                Mistake mistake = mistakes.get(i);

                System.out.println();
                System.out.println((i + 1) + ". Question: "
                        + mistake.question.getText());

                if (mistake.tooSlow) {
                    System.out.println("   Your answer: " + mistake.playerAnswer
                            + " (Too slow)");
                } else {
                    System.out.println("   Your answer: " + mistake.playerAnswer);
                }

                System.out.println("   Correct answer: "
                        + mistake.question.getAnswer());
            }

            System.out.println();
            System.out.println("You have " + mistakes.size()
                    + " questions to review. Keep practising!");
        }

        System.out.println("====================================");
    }
}
