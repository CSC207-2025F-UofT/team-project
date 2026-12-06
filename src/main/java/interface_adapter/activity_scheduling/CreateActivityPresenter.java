package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.CreateActivityOutputBoundary;
import use_case.activity_scheduling.CreateActivityOutputData;

public class CreateActivityPresenter
        implements CreateActivityOutputBoundary {

    private final ActivitySchedulingViewModel viewModel;

    public CreateActivityPresenter(
            ActivitySchedulingViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            CreateActivityOutputData outputData) {

        viewModel.setError("");

        viewModel.setSuccessMessage(
                outputData.getName()
                        + " added successfully!");

        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setSuccessMessage("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
