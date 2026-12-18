import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

/**
 * Flashcard Quiz - a small console app to learn with your own question sets.
 *
 * Start it from the project folder, so it finds the "decks" folder.
 */
public class Main {

    private static final Path DECKS_FOLDER = Path.of("decks");
    private static final Path RESULTS_FILE = Path.of("results.csv");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ResultLog log = new ResultLog(RESULTS_FILE);

        System.out.println("==============================");
        System.out.println("        Flashcard Quiz");
        System.out.println("==============================");

        List<Path> deckFiles = findDeckFiles();
        if (deckFiles.isEmpty()) {
            System.out.println("No decks found. Put .csv files into the \"decks\" folder.");
            return;
        }

        while (true) {
            Deck deck = chooseDeck(scanner, deckFiles);
            if (deck == null) {
                System.out.println("Bye, good luck with your exams!");
                return;
            }
            if (deck.size() == 0) {
                System.out.println("This deck has no cards.");
                continue;
            }

            QuizSession.Mode mode = chooseMode(scanner);
            QuizSession session = new QuizSession(deck, mode, scanner);
            int correct = session.run();

            System.out.println();
            if (session.wasStoppedEarly()) {
                System.out.println("Quiz stopped early - result not saved.");
                System.out.println();
                continue;
            }
            System.out.println("Result: " + correct + "/" + deck.size()
                    + " correct on the first try.");

            try {
                log.save(deck.getName(), correct, deck.size());
                log.printHistory(deck.getName(), 5);
            } catch (IOException e) {
                System.out.println("Could not save the result: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static List<Path> findDeckFiles() {
        if (!Files.isDirectory(DECKS_FOLDER)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(DECKS_FOLDER)) {
            return files.filter(f -> f.toString().endsWith(".csv")).sorted().toList();
        } catch (IOException e) {
            System.out.println("Could not read the decks folder: " + e.getMessage());
            return List.of();
        }
    }

    /** Shows the deck menu. Returns the loaded deck, or null to exit. */
    private static Deck chooseDeck(Scanner scanner, List<Path> deckFiles) {
        System.out.println("Choose a deck:");
        for (int i = 0; i < deckFiles.size(); i++) {
            String name = deckFiles.get(i).getFileName().toString().replaceFirst("\\.csv$", "");
            System.out.println("  " + (i + 1) + ") " + name);
        }
        System.out.println("  0) Exit");

        int choice = readNumber(scanner, 0, deckFiles.size());
        if (choice == 0) {
            return null;
        }
        try {
            return Deck.loadFromFile(deckFiles.get(choice - 1));
        } catch (IOException e) {
            System.out.println("Could not load the deck: " + e.getMessage());
            return new Deck("empty", List.of());
        }
    }

    private static QuizSession.Mode chooseMode(Scanner scanner) {
        System.out.println("Choose a mode:");
        System.out.println("  1) Type the answer (for short answers)");
        System.out.println("  2) Flip the card and rate yourself (for longer answers)");
        int choice = readNumber(scanner, 1, 2);
        return (choice == 1) ? QuizSession.Mode.TYPE : QuizSession.Mode.FLIP;
    }

    /** Reads a number between min and max, asking again on wrong input. */
    private static int readNumber(Scanner scanner, int min, int max) {
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                return min; // input closed: behave like "exit"
            }
            String input = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException ignored) {
                // falls through to the message below
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
