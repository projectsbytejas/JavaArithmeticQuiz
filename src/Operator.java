/**
 * Operator.java
 *
 * The four arithmetic operations the quiz can ask about.
 *
 * Why an enum?
 *   The set of operators is fixed, so an enum is safer than raw characters or
 *   strings ("+" vs "plus" vs "add"): the compiler stops us from using a value
 *   that does not exist. Each constant also knows its own symbol and how to
 *   calculate its own result, so the rest of the program never needs a long
 *   if/else chain on the operator.
 */
public enum Operator {

    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("x"),
    DIVIDE("/");

    /** The character shown to the player, e.g. "x" in "12 x 7 = ?". */
    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    /**
     * Calculates "left (this operator) right".
     *
     * For DIVIDE the result must be a whole number. The question generator
     * guarantees this, and the check below is a safety net: if a developer ever
     * writes a generator bug, we find out immediately instead of silently
     * showing the player a question with a wrong answer.
     *
     * @throws ArithmeticException      if dividing by zero
     * @throws IllegalArgumentException if a division does not give a whole number
     */
    public int apply(int left, int right) {
        switch (this) {
            case ADD:
                return left + right;
            case SUBTRACT:
                return left - right;
            case MULTIPLY:
                return left * right;
            case DIVIDE:
                if (right == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                if (left % right != 0) {
                    throw new IllegalArgumentException(
                            "Division must give a whole number: " + left + " / " + right);
                }
                return left / right;
            default:
                throw new IllegalStateException("Unknown operator: " + this);
        }
    }
}
