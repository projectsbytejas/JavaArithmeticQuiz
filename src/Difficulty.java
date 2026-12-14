import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Difficulty.java
 *
 * The three difficulty tiers. Each tier is a bundle of settings, so the rest of
 * the program never contains "if (difficulty == HARD) ..." rules. To change how
 * a tier behaves, or to add a new tier (say EXPERT), only this file changes and
 * the menu picks it up automatically because it loops over Difficulty.values().
 *
 * Settings per tier:
 *   maxNumber         - largest operand used for + and -
 *   maxFactor         - largest operand used for x and / (times-table style)
 *   allowedOperators  - which operations can appear
 *   questionCount     - questions in one round
 *   timeLimitSeconds  - seconds allowed per question (0 = no time limit)
 *   pointsPerQuestion - base points for a correct answer
 */
public enum Difficulty {

    //          label     maxNum maxFactor operators                                                       questions time points
    EASY  ("Easy",   10,  0,
            new Operator[] {Operator.ADD, Operator.SUBTRACT},
            10, 0, 10),

    MEDIUM("Medium", 50, 10,
            new Operator[] {Operator.ADD, Operator.SUBTRACT, Operator.MULTIPLY},
            10, 0, 20),

    HARD  ("Hard",  100, 12,
            new Operator[] {Operator.ADD, Operator.SUBTRACT, Operator.MULTIPLY, Operator.DIVIDE},
            10, 15, 30);

    private final String label;
    private final int maxNumber;
    private final int maxFactor;
    private final List<Operator> allowedOperators;
    private final int questionCount;
    private final int timeLimitSeconds;
    private final int pointsPerQuestion;

    Difficulty(String label, int maxNumber, int maxFactor, Operator[] operators,
               int questionCount, int timeLimitSeconds, int pointsPerQuestion) {
        this.label = label;
        this.maxNumber = maxNumber;
        this.maxFactor = maxFactor;
        // Read-only list: other classes can look at it but cannot change it.
        this.allowedOperators = Collections.unmodifiableList(Arrays.asList(operators));
        this.questionCount = questionCount;
        this.timeLimitSeconds = timeLimitSeconds;
        this.pointsPerQuestion = pointsPerQuestion;
    }

    public String getLabel() {
        return label;
    }

    public int getMaxNumber() {
        return maxNumber;
    }

    public int getMaxFactor() {
        return maxFactor;
    }

    public List<Operator> getAllowedOperators() {
        return allowedOperators;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public int getPointsPerQuestion() {
        return pointsPerQuestion;
    }

    public boolean hasTimeLimit() {
        return timeLimitSeconds > 0;
    }

    /** One-line description for the menu, built from the settings above. */
    public String getDescription() {
        StringBuilder text = new StringBuilder();
        text.append("numbers up to ").append(maxNumber).append(", operators: ");
        for (Operator op : allowedOperators) {
            text.append(op.getSymbol()).append(' ');
        }
        if (hasTimeLimit()) {
            text.append("| ").append(timeLimitSeconds).append("s per question");
        }
        return text.toString().trim();
    }
}
