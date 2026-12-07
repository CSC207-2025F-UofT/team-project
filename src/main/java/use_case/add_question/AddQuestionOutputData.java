package use_case.add_question;

/**
 * Output Data object containing the result of adding a Question.
 */
public class AddQuestionOutputData {
    private final String questionText;
    private final int totalAnswersCount;
    private final String message;
    private final int questionsAdded;

    /**
     * Constructs an AddQuestionOutputData object with the result of adding a question.
     *
     * @param questionText the text of the question that was added.
     *
     * @param totalAnswersCount the total number of answers saved for the question.
     *
     * @param message the status message describing the outcome.
     *
     * @param questionsAdded the total number of questions added in the current session.
     */
    public AddQuestionOutputData(String questionText,
                                 int totalAnswersCount,
                                 String message,
                                 int questionsAdded) {
        this.questionText = questionText;
        this.totalAnswersCount = totalAnswersCount;
        this.message = message;
        this.questionsAdded = questionsAdded;
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getTotalAnswersCount() {
        return totalAnswersCount;
    }

    public String getMessage() {
        return message;
    }

    public int getQuestionsAdded() {
        return questionsAdded;
    }
}
