package trivia.use_case.generate_quiz;

import java.util.List;

/** Preview of a generated quiz, with no entities inside. */
public final class GenerateQuizOutputData {
    private final String title;
    private final List<String> questionTexts;
    private final List<List<String>> answerChoices;

    public GenerateQuizOutputData(String title, List<String> questionTexts,
                                  List<List<String>> answerChoices) {
        this.title = title;
        this.questionTexts = List.copyOf(questionTexts);
        this.answerChoices = List.copyOf(answerChoices);
    }

    public String getTitle() {
        return title;
    }

    public List<String> getQuestionTexts() {
        return questionTexts;
    }

    public List<List<String>> getAnswerChoices() {
        return answerChoices;
    }
}
