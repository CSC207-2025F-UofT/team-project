package use_case.edit_quiz;

import java.util.List;

/**
 * Everything the Edit quiz screen needs to show the current draft.
 */

public class EditQuizOutputData {
    private final String title;
    private final List<String> libraryNames;
    private final List<String> questionTexts;
    private final List<List<String>> optionTexts;
    private final List<List<List<Integer>>> weights;
    private final boolean canUndo;

    /**
     * @param libraryNames  the libraries, in the order used for every row of weights
     * @param questionTexts one entry per question
     * @param optionTexts   optionTexts.get(q) are the options of question q
     * @param weights       weights.get(q).get(o).get(l) is the points option o of question q gives library l
     * @param canUndo       whether there is a change to undo
     */

    public EditQuizOutputData(String title, List<String> libraryNames, List<String> questionTexts,
                              List<List<String>> optionTexts, List<List<List<Integer>>> weights,
                              boolean canUndo) {
        this.title = title;
        this.libraryNames = List.copyOf(libraryNames);
        this.questionTexts = List.copyOf(questionTexts);
        this.optionTexts = List.copyOf(optionTexts);
        this.weights = List.copyOf(weights);
        this.canUndo = canUndo;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getLibraryNames() {
        return libraryNames;
    }

    public int getQuestionCount() {
        return questionTexts.size();
    }

    public List<String> getQuestionTexts() {
        return questionTexts;
    }

    public List<List<String>> getOptionTexts() {
        return optionTexts;
    }

    public List<List<List<Integer>>> getWeights() {
        return weights;
    }

    public boolean canUndo() {
        return canUndo;
    }
}
