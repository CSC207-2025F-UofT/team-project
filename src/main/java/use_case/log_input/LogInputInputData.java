package use_case.log_input;

/**
 * Input Data for the Log Input Use Case.
 */
public class LogInputInputData {
    private final String teamName;
    private final String questionText;
    private final String guess;
    private final boolean correct;
    private final int pointsAwarded;

    /**
     * Creates the input data for logging one guess.
     * @param teamName the name of the team that made the guess
     * @param questionText the question the guess was for
     * @param guess the text the team guessed
     * @param correct whether the guess matched an answer on the board
     * @param pointsAwarded the points the guess earned (0 if wrong)
     */
    public LogInputInputData(String teamName, String questionText, String guess, boolean correct, int pointsAwarded) {
        this.teamName = teamName;
        this.questionText = questionText;
        this.guess = guess;
        this.correct = correct;
        this.pointsAwarded = pointsAwarded;
    }
    public String getTeamName() {
        return teamName;
    }
    public String getQuestionText() {
        return questionText;
    }
    public String getGuess() {
        return guess;
    }
    public boolean isCorrect() {
        return correct;
    }
    public int getPointsAwarded() {
        return pointsAwarded;
    }
}
