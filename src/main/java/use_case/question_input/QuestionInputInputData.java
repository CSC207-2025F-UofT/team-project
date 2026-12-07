package use_case.question_input;

/**
 * Input Data for the Question Input Use Case.
 */
public class QuestionInputInputData {
    private final String guessText;

    /**
     * Creates the input data for a guess.
     * @param guessText the text the team typed in as their guess
     */
    public QuestionInputInputData(String guessText) {
        this.guessText = guessText;
    }

    public String getGuessText() {
        return guessText;
    }
}
