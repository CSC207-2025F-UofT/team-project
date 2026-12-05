package interface_adapter.edit_quiz;

import use_case.edit_quiz.EditQuizOutputBoundary;
import use_case.edit_quiz.EditQuizOutputData;

public class EditQuizPresenter implements EditQuizOutputBoundary {
    static final String SAVED_MESSAGE = "Saved! The new edition is on the shelf.";

    private final EditQuizViewModel viewModel;

    public EditQuizPresenter(EditQuizViewModel viewModel) {
        this.viewModel = viewModel;
    }

    // Draft loaded or changed
    @Override
    public void prepareEditorView(EditQuizOutputData outputData) {
        showDraft(outputData);
        viewModel.setMessage(null);
        viewModel.setError(null);
        viewModel.firePropertyChanged();
    }

    // Draft saved
    @Override
    public void prepareSavedView(EditQuizOutputData outputData) {
        showDraft(outputData);
        viewModel.setMessage(SAVED_MESSAGE);
        viewModel.setError(null);
        viewModel.firePropertyChanged();
    }

    // Change not made
    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(null);
        viewModel.setError(error);
        viewModel.firePropertyChanged();
    }

    /** Copies the draft from the output data into the view model. */
    private void showDraft(EditQuizOutputData outputData) {
        viewModel.setTitle(outputData.getTitle());
        viewModel.setLibraryNames(outputData.getLibraryNames());
        viewModel.setQuestionTexts(outputData.getQuestionTexts());
        viewModel.setOptionTexts(outputData.getOptionTexts());
        viewModel.setWeights(outputData.getWeights());
        viewModel.setMinOptions(outputData.getMinOptions());
        viewModel.setMaxOptions(outputData.getMaxOptions());
        viewModel.setCanUndo(outputData.canUndo());
        viewModel.setUnsavedChanges(outputData.hasUnsavedChanges());
    }
}

