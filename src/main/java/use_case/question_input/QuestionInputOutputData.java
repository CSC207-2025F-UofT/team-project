package use_case.question_input;

/**
 * Output Data for the Question Input (Guess Input) Use Case.
 */
public class QuestionInputOutputData {
    private final Boolean correctAnswer;
    private final Integer pointsAwarded;
    private final Integer playerAnswerIndex;
    // these 3 are for the log_input basically
    private final String teamName;
    private final String questionText;
    private final String guess;

    /**
     * Creates the output data for a checked guess.
     * @param correctAnswer whether the guess matched an answer on the board
     * @param pointsAwarded the points the guess earned (0 if wrong)
     * @param playerAnswerIndex the position of the matched answer on the board, or -1 if wrong
     * @param teamName the name of the team that made the guess
     * @param questionText the question the guess was for
     * @param guess the text the team guessed
     */
    public QuestionInputOutputData(Boolean correctAnswer, Integer pointsAwarded, Integer playerAnswerIndex, String teamName, String questionText, String guess) {
        this.correctAnswer = correctAnswer;
        this.pointsAwarded = pointsAwarded;
        this.playerAnswerIndex = playerAnswerIndex;
        this.teamName = teamName;
        this.questionText = questionText;
        this.guess = guess;
    }

    public Boolean getCorrectAnswer() {
        return correctAnswer;
    }
    public Integer getPointsAwarded() {
        return pointsAwarded;
    }
    public Integer getPlayerAnswerIndex() {
        return playerAnswerIndex;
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
}
