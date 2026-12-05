package use_case.edit_quiz;

import java.util.ArrayList;
import java.util.List;

/**
 * The new content for one question, as typed on the Edit quiz screen.
 */

public class EditQuizInputData {
    private final int questionIndex;
    private final String questionText;
    private final List<String> optionTexts;
    private final List<List<Integer>> weights;

    public EditQuizInputData(int questionIndex, String questionText,
                             List<String> optionTexts, List<List<Integer>> weights) {
        this.questionIndex = questionIndex;
        this.questionText = questionText;
        this.optionTexts = List.copyOf(optionTexts);
        List<List<Integer>> copy = new ArrayList<>();
        for (List<Integer> row : weights) {
            copy.add(List.copyOf(row));
        }
        this.weights = List.copyOf(copy);
    }

    /** Which question to replace. */
    public int getQuestionIndex() {
        return questionIndex;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptionTexts() {
        return optionTexts;
    }

    public List<List<Integer>> getWeights() {
        return weights;
    }
}
