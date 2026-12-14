import java.util.List;
import java.util.Random;

/**
 * QuestionGenerator.java
 *
 * Creates random questions that follow the rules of a Difficulty tier.
 *
 * The three rules that make every question fair:
 *   1. Subtraction never gives a negative answer  (we swap the numbers if needed).
 *   2. Division always gives a whole number       (we build the question backwards,
 *                                                  see makeDivision).
 *   3. x and / use times-table sized numbers      (up to maxFactor), because
 *                                                  87 x 93 is not a fun mental sum.
 *
 * The Random object is passed in through the constructor. In the real game we
 * use a normal Random; in the self-test we pass Random(42) so the "random"
 * questions are the same on every run and a failure can be reproduced.
 */
public class QuestionGenerator {

    private final Random random;

    /** Normal use: a different random sequence every run. */
    public QuestionGenerator() {
        this(new Random());
    }

    /** For testing: pass a Random with a fixed seed. */
    public QuestionGenerator(Random random) {
        this.random = random;
    }

    /** Builds one random question for the given difficulty. */
    public Question generate(Difficulty difficulty) {
        List<Operator> operators = difficulty.getAllowedOperators();
        Operator operator = operators.get(random.nextInt(operators.size()));

        switch (operator) {
            case ADD:
                return makeAddition(difficulty);
            case SUBTRACT:
                return makeSubtraction(difficulty);
            case MULTIPLY:
                return makeMultiplication(difficulty);
            case DIVIDE:
                return makeDivision(difficulty);
            default:
                throw new IllegalStateException("Unknown operator: " + operator);
        }
    }

    private Question makeAddition(Difficulty difficulty) {
        int a = randomBetween(1, difficulty.getMaxNumber());
        int b = randomBetween(1, difficulty.getMaxNumber());
        return new Question(a, Operator.ADD, b);
    }

    private Question makeSubtraction(Difficulty difficulty) {
        int a = randomBetween(1, difficulty.getMaxNumber());
        int b = randomBetween(1, difficulty.getMaxNumber());
        // Rule 1: keep the bigger number first so the answer is never negative.
        if (a < b) {
            int temp = a;
            a = b;
            b = temp;
        }
        return new Question(a, Operator.SUBTRACT, b);
    }

    private Question makeMultiplication(Difficulty difficulty) {
        // Start at 2 so we do not get boring "x 1" questions.
        int a = randomBetween(2, difficulty.getMaxFactor());
        int b = randomBetween(2, difficulty.getMaxFactor());
        return new Question(a, Operator.MULTIPLY, b);
    }

    /**
     * Rule 2: build the question backwards.
     *
     * If we picked the dividend and divisor randomly, most pairs (like 47 / 6)
     * would leave a remainder. Instead we pick the divisor and the answer
     * first, then multiply them to get the dividend:
     *      divisor = 7, answer = 9  ->  dividend = 63  ->  "63 / 7 = ?"
     * The division is therefore always exact.
     */
    private Question makeDivision(Difficulty difficulty) {
        int divisor = randomBetween(2, difficulty.getMaxFactor());
        int answer = randomBetween(2, difficulty.getMaxFactor());
        int dividend = divisor * answer;
        return new Question(dividend, Operator.DIVIDE, divisor);
    }

    /** Random whole number from min to max, both included. */
    private int randomBetween(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
