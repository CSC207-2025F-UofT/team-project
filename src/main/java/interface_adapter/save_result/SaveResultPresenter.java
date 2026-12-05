package interface_adapter.save_result;

import use_case.save_result.SaveResultOutputBoundary;
import use_case.save_result.SaveResultOutputData;

public class SaveResultPresenter implements SaveResultOutputBoundary {
    private final SaveResultViewModel viewModel;

    public SaveResultPresenter(SaveResultViewModel viewModel) {
        this.viewModel = viewModel;
    }

    // Thank you page
    @Override
    public void prepareSuccessView(SaveResultOutputData outputData) {
        viewModel.setError(null);
        viewModel.setMessage("Thanks, " + outputData.savedResult().userName() + "! Your "
                + outputData.libraryName() + " result was saved.");
        viewModel.setSavedResult(outputData.savedResult());
        viewModel.firePropertyChanged();
    }

    // Throw warning
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.setSavedResult(null);
        viewModel.firePropertyChanged();
    }
}