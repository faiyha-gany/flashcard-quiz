/**
 * A single flashcard with a question and its answer.
 */
public class Flashcard {

    private final String question;
    private final String answer;

    public Flashcard(String question, String answer) {
        this.question = question.trim();
        this.answer = answer.trim();
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    /**
     * Checks a typed answer. Upper/lower case and extra spaces are ignored,
     * so "  Public static VOID main " counts as "public static void main".
     */
    public boolean isCorrect(String userAnswer) {
        return normalize(userAnswer).equals(normalize(answer));
    }

    private static String normalize(String text) {
        return text.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
