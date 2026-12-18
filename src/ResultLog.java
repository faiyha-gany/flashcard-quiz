import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Saves every finished quiz to results.csv, so you can see your progress over time.
 *
 * Format: date;deck;correct;total;percent
 */
public class ResultLog {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Path file;

    public ResultLog(Path file) {
        this.file = file;
    }

    public void save(String deckName, int correct, int total) throws IOException {
        int percent = (total == 0) ? 0 : Math.round(100f * correct / total);
        String line = LocalDateTime.now().format(FORMAT) + ";" + deckName + ";"
                + correct + ";" + total + ";" + percent + System.lineSeparator();

        if (!Files.exists(file)) {
            Files.writeString(file, "date;deck;correct;total;percent" + System.lineSeparator(),
                    StandardCharsets.UTF_8);
        }
        Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    /** Prints the last few results for one deck. */
    public void printHistory(String deckName, int howMany) throws IOException {
        if (!Files.exists(file)) {
            System.out.println("No results saved yet.");
            return;
        }

        List<String> matching = Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .skip(1) // header
                .filter(line -> line.split(";")[1].equals(deckName))
                .toList();

        if (matching.isEmpty()) {
            System.out.println("No results for this deck yet.");
            return;
        }

        System.out.println("Your last results for \"" + deckName + "\":");
        int start = Math.max(0, matching.size() - howMany);
        for (String line : matching.subList(start, matching.size())) {
            String[] p = line.split(";");
            System.out.println("  " + p[0] + "   " + p[2] + "/" + p[3] + " (" + p[4] + "%)");
        }
    }
}
