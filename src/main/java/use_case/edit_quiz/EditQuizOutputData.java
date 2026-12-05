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
    private final int minOptions;
    private final int maxOptions;
    private final boolean canUndo;
    private final boolean hasUnsavedChanges;

    public EditQuizOutputData(String title, List<String> libraryNames, List<String> questionTexts,
                              List<List<String>> optionTexts, List<List<List<Integer>>> weights,
                              int minOptions, int maxOptions,
                              boolean canUndo, boolean hasUnsavedChanges) {
        this.title = title;
        this.libraryNames = List.copyOf(libraryNames);
        this.questionTexts = List.copyOf(questionTexts);
        this.optionTexts = List.copyOf(optionTexts);
        this.weights = List.copyOf(weights);
        this.minOptions = minOptions;
        this.maxOptions = maxOptions;
        this.canUndo = canUndo;
        this.hasUnsavedChanges = hasUnsavedChanges;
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

    public int getMinOptions() {
        return minOptions;
    }

    public int getMaxOptions() {
        return maxOptions;
    }

    public boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }
}
