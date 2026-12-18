import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Runs one quiz round through a deck.
 *
 * Two modes:
 *  - TYPE:  you type the answer, the program checks it.
 *  - FLIP:  you think of the answer, then see it and say if you knew it
 *           (better for longer answers that are hard to type exactly).
 *
 * Cards you got wrong come back in a review round at the end.
 */
public class QuizSession {

    public enum Mode { TYPE, FLIP }

    private final Deck deck;
    private final Mode mode;
    private final Scanner scanner;

    private int firstTryCorrect = 0;
    private boolean quit = false;
    private boolean firstRoundUnfinished = false;

    public QuizSession(Deck deck, Mode mode, Scanner scanner) {
        this.deck = deck;
        this.mode = mode;
        this.scanner = scanner;
    }

    /** True if the user stopped the first round early with "q". */
    public boolean wasStoppedEarly() {
        return quit && firstRoundUnfinished;
    }

    /** Runs the quiz and returns how many cards were right on the first try. */
    public int run() {
        List<Flashcard> wrong = askCards(deck.shuffledCards(), true);
        if (quit) {
            return firstTryCorrect;
        }

        // Review round: repeat wrong cards until all are answered correctly
        // (or the user types "q" to stop).
        int round = 1;
        while (!wrong.isEmpty()) {
            System.out.println();
            System.out.println("=== Review round " + round + ": " + wrong.size()
                    + " card(s) to repeat (type q to stop) ===");
            wrong = askCards(wrong, false);
            if (wrong == null) {
                break; // user quit
            }
            round++;
        }
        return firstTryCorrect;
    }

    /**
     * Asks every card in the list once.
     * Returns the cards answered wrong, or null if the user typed "q".
     */
    private List<Flashcard> askCards(List<Flashcard> cards, boolean firstRound) {
        List<Flashcard> wrong = new ArrayList<>();

        for (int i = 0; i < cards.size(); i++) {
            Flashcard card = cards.get(i);
            System.out.println();
            System.out.println("[" + (i + 1) + "/" + cards.size() + "] " + card.getQuestion());

            Boolean correct = (mode == Mode.TYPE) ? askTyped(card) : askFlip(card);
            if (correct == null) { // "q" pressed
                quit = true;
                firstRoundUnfinished = firstRound;
                return firstRound ? wrong : null;
            }

            if (correct) {
                if (firstRound) {
                    firstTryCorrect++;
                }
            } else {
                wrong.add(card);
            }
        }
        return wrong;
    }

    /** TYPE mode. Returns true/false, or null if the user quits. */
    private Boolean askTyped(Flashcard card) {
        System.out.print("Your answer: ");
        String input = readLine();
        if (input.trim().equalsIgnoreCase("q")) {
            return null;
        }
        if (card.isCorrect(input)) {
            System.out.println("Correct!");
            return true;
        }
        System.out.println("Not quite. Correct answer: " + card.getAnswer());
        return false;
    }

    /** FLIP mode. Returns true/false, or null if the user quits. */
    private Boolean askFlip(Flashcard card) {
        System.out.print("Press Enter to show the answer...");
        String input = readLine();
        if (input.trim().equalsIgnoreCase("q")) {
            return null;
        }
        System.out.println("Answer: " + card.getAnswer());

        while (true) {
            System.out.print("Did you know it? (y/n): ");
            String reply = readLine().trim().toLowerCase();
            if (reply.equals("y")) return true;
            if (reply.equals("n")) return false;
            if (reply.equals("q")) return null;
        }
    }

    /** Reads one line. If the input has ended, it behaves like typing "q". */
    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : "q";
    }
}
