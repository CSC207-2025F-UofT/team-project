package trivia.use_case.generate_quiz;

/** Raised when the trivia source cannot supply what was asked for. */
public final class TriviaSourceException extends Exception {
    private final boolean notEnoughQuestions;

    public TriviaSourceException(String message, boolean notEnoughQuestions) {
        super(message);
        this.notEnoughQuestions = notEnoughQuestions;
    }

    public boolean isNotEnoughQuestions() {
        return notEnoughQuestions;
    }
}
