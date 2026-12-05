package use_case.load_question;

import java.util.ArrayList;

public class LoadQuestionOutputData {
    private final String questionText;
    private final int answerCount;
    private final ArrayList<Integer> answerPoints;

    public LoadQuestionOutputData(String questionText, int answerCount, ArrayList<Integer> answerPoints) {
        this.questionText = questionText;
        this.answerCount = answerCount;
        this.answerPoints = answerPoints;
    }

    public String getQuestionText() { return questionText; }
    public int getAnswerCount() { return answerCount; }
    public ArrayList<Integer> getAnswerPoints() { return answerPoints; }
}
