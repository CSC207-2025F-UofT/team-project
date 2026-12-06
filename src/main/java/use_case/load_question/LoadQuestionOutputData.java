package use_case.load_question;

import java.util.ArrayList;

/**
 * The OutputData for the LoadQuestion use case
 */
public class LoadQuestionOutputData {
    private final String questionText;
    private final int answerCount;
    private final ArrayList<Integer> answerPoints;

    public LoadQuestionOutputData(String questionText, int answerCount, ArrayList<Integer> answerPoints) {
        this.questionText = questionText;
        this.answerCount = answerCount;
        this.answerPoints = answerPoints;
    }

    /**
     * @return the questionText associated with the question that was loaded
     */
    public String getQuestionText() {
        return questionText;
    }

    /**
     * @return the number of answers associated with the question that was loaded
     */
    public int getAnswerCount() {
        return answerCount;
    }

    /**
     * @return a list of the points associated to the answers of the question that was loaded
     */
    public ArrayList<Integer> getAnswerPoints() {
        return answerPoints;
    }
}
