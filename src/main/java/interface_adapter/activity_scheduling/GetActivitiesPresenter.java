package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.GetActivitiesOutputBoundary;
import use_case.activity_scheduling.GetActivitiesOutputData;

import java.util.Collections;

public class GetActivitiesPresenter
        implements GetActivitiesOutputBoundary {

    private final ActivitySchedulingViewModel viewModel;

    public GetActivitiesPresenter(
            ActivitySchedulingViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            GetActivitiesOutputData outputData) {

        viewModel.setActivities(outputData.getActivities());
        viewModel.setError("");
        viewModel.setSuccessMessage("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setActivities(Collections.emptyList());
        viewModel.setError(errorMessage);
        viewModel.setSuccessMessage("");
        viewModel.firePropertyChanged();
    }
}
