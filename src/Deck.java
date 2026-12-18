import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A deck is a named list of flashcards, loaded from a CSV file.
 *
 * File format (one card per line):
 *   question;answer
 * Lines that are empty or start with # are ignored.
 */
public class Deck {

    private final String name;
    private final List<Flashcard> cards;

    public Deck(String name, List<Flashcard> cards) {
        this.name = name;
        this.cards = cards;
    }

    public static Deck loadFromFile(Path file) throws IOException {
        List<Flashcard> cards = new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue; // skip empty lines and comments
            }

            String[] parts = line.split(";", 2);
            if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
                System.out.println("Warning: line " + (i + 1) + " in " + file.getFileName()
                        + " is not in the format question;answer - skipped.");
                continue;
            }
            cards.add(new Flashcard(parts[0], parts[1]));
        }

        // "java-basics.csv" -> "java-basics"
        String fileName = file.getFileName().toString();
        String deckName = fileName.replaceFirst("\\.csv$", "");
        return new Deck(deckName, cards);
    }

    public String getName() {
        return name;
    }

    public int size() {
        return cards.size();
    }

    /** Returns a shuffled copy, so the original order stays unchanged. */
    public List<Flashcard> shuffledCards() {
        List<Flashcard> copy = new ArrayList<>(cards);
        Collections.shuffle(copy);
        return copy;
    }
}
