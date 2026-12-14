/**
 * Question.java
 *
 * One arithmetic question, for example "12 x 7 = ?" with the answer 84.
 *
 * The object is immutable: all fields are final and set once in the
 * constructor, so a question can never be changed after it is created.
 * The correct answer is calculated by the Operator itself, so a Question
 * cannot hold an answer that disagrees with its numbers.
 */
public class Question {

    private final int firstNumber;
    private final Operator operator;
    private final int secondNumber;
    private final int answer;

    public Question(int firstNumber, Operator operator, int secondNumber) {
        this.firstNumber = firstNumber;
        this.operator = operator;
        this.secondNumber = secondNumber;
        this.answer = operator.apply(firstNumber, secondNumber);
    }

    public int getFirstNumber() {
        return firstNumber;
    }

    public Operator getOperator() {
        return operator;
    }

    public int getSecondNumber() {
        return secondNumber;
    }

    public int getAnswer() {
        return answer;
    }

    /** The text shown to the player, e.g. "12 x 7 = ?". */
    public String getText() {
        return firstNumber + " " + operator.getSymbol() + " " + secondNumber + " = ?";
    }

    public boolean isCorrect(int playerAnswer) {
        return playerAnswer == answer;
    }
}
