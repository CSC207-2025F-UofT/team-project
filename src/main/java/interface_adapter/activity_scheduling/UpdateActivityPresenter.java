package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.UpdateActivityOutputBoundary;

public class UpdateActivityPresenter
        implements UpdateActivityOutputBoundary {

    private final ActivitySchedulingViewModel viewModel;

    public UpdateActivityPresenter(
            ActivitySchedulingViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String message) {
        viewModel.setError("");
        viewModel.setSuccessMessage(message);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
