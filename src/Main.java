import java.util.List;
import java.util.Scanner;

/**
 * Main.java
 *
 * The entry point (the class with main) and the menu. It asks the player's
 * name once, then repeats the main menu until the player chooses Quit:
 *
 *      1. Play    -> choose a difficulty -> QuizGame.play(...)
 *      2. How to play
 *      3. High scores
 *      4. Quit
 *
 * Main only deals with menus. The game rules live in QuizGame, the tier
 * settings in Difficulty, and the leaderboard in HighScoreManager.
 */
public class Main {

    /** Created in the folder where the program is run. */
    private static final String HIGH_SCORE_FILE = "highscores.txt";

    public static void main(String[] args) {
        // One Scanner for the whole program (see the note in QuizGame).
        Scanner scanner = new Scanner(System.in);
        HighScoreManager highScores = new HighScoreManager(HIGH_SCORE_FILE);
        QuizGame game = new QuizGame(scanner, new QuestionGenerator(), highScores);

        printWelcome();
        String playerName = askPlayerName(scanner);
        System.out.println("Hello, " + playerName + "!");

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readLine(scanner);
            if (choice == null) {
                break;                                  // input ended (Ctrl+D / Ctrl+Z)
            }
            switch (choice) {
                case "1":
                    playRound(scanner, game, playerName);
                    break;
                case "2":
                    printInstructions();
                    break;
                case "3":
                    printHighScores(highScores);
                    break;
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Please choose 1, 2, 3 or 4.");
            }
        }

        System.out.println();
        System.out.println("Thanks for playing. Goodbye!");
        scanner.close();
    }

    // ------------------------------------------------------------------
    // Menu actions
    // ------------------------------------------------------------------

    private static void playRound(Scanner scanner, QuizGame game, String playerName) {
        Difficulty difficulty = chooseDifficulty(scanner);
        if (difficulty != null) {
            game.play(difficulty, playerName);
        }
    }

    /**
     * Shows the tiers and returns the chosen one (or null for "Back").
     * The menu is built by looping over Difficulty.values(), so a new tier
     * added to the enum shows up here without changing this method.
     */
    private static Difficulty chooseDifficulty(Scanner scanner) {
        Difficulty[] tiers = Difficulty.values();
        while (true) {
            System.out.println();
            System.out.println("Choose a difficulty:");
            for (int i = 0; i < tiers.length; i++) {
                System.out.println("  " + (i + 1) + ". " + tiers[i].getLabel()
                        + " - " + tiers[i].getDescription());
            }
            System.out.println("  0. Back");
            System.out.print("Your choice: ");

            String input = readLine(scanner);
            if (input == null || input.equals("0")) {
                return null;
            }
            try {
                int number = Integer.parseInt(input);
                if (number >= 1 && number <= tiers.length) {
                    return tiers[number - 1];
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("Invalid choice, please try again.");
        }
    }

    private static void printHighScores(HighScoreManager highScores) {
        System.out.println();
        System.out.println("========== HIGH SCORES ==========");
        for (Difficulty tier : Difficulty.values()) {
            System.out.println();
            System.out.println(tier.getLabel() + ":");
            List<ScoreEntry> top = highScores.getTopScores(tier);
            if (top.isEmpty()) {
                System.out.println("  (no scores yet)");
            }
            for (int i = 0; i < top.size(); i++) {
                ScoreEntry entry = top.get(i);
                System.out.println(String.format("  %d. %-15s %5d",
                        i + 1, entry.getPlayerName(), entry.getScore()));
            }
        }
        System.out.println("=================================");
    }

    // ------------------------------------------------------------------
    // Text screens and input helpers
    // ------------------------------------------------------------------

    private static void printWelcome() {
        System.out.println("=====================================");
        System.out.println("      ARITHMETIC QUIZ GAME");
        System.out.println("=====================================");
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("MAIN MENU");
        System.out.println("  1. Play");
        System.out.println("  2. How to play");
        System.out.println("  3. High scores");
        System.out.println("  4. Quit");
        System.out.print("Your choice: ");
    }

    private static void printInstructions() {
        System.out.println();
        System.out.println("HOW TO PLAY");
        System.out.println("  - Pick a difficulty. Each round has 10 questions.");
        System.out.println("  - Type your answer and press Enter. Type q to quit a round.");
        System.out.println("  - Correct answers earn points: Easy 10, Medium 20, Hard 30.");
        System.out.println("  - 3 or more correct answers in a row earn 50% bonus points.");
        System.out.println("  - Hard mode has a time limit for every question.");
        System.out.println("  - Subtraction answers are never negative and division answers");
        System.out.println("    are always whole numbers.");
    }

    private static String askPlayerName(Scanner scanner) {
        System.out.print("Enter your name (press Enter to use 'Player'): ");
        return ScoreEntry.cleanName(readLine(scanner));
    }

    /** Reads one trimmed line, or returns null if the input has ended. */
    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }
}
