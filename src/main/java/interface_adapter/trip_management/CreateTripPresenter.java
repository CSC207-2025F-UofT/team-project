package interface_adapter.trip_management;

import use_case.trip_management.CreateTripOutputBoundary;
import use_case.trip_management.CreateTripOutputData;

public class CreateTripPresenter
        implements CreateTripOutputBoundary {

    private final CreateTripViewModel viewModel;

    public CreateTripPresenter(CreateTripViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            CreateTripOutputData outputData) {

        viewModel.setTripId(outputData.getTripId());
        viewModel.setDestination(outputData.getDestination());
        viewModel.setStartDate(
                outputData.getStartDate().toString());
        viewModel.setEndDate(
                outputData.getEndDate().toString());

        viewModel.setSuccessMessage(
                "Trip to " + outputData.getDestination()
                        + " created successfully!");

        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setTripId("");
        viewModel.setDestination("");
        viewModel.setStartDate("");
        viewModel.setEndDate("");
        viewModel.setSuccessMessage("");

        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
