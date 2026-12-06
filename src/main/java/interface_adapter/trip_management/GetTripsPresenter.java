package interface_adapter.trip_management;

import use_case.trip_management.GetTripsOutputBoundary;
import use_case.trip_management.GetTripsOutputData;

public class GetTripsPresenter implements GetTripsOutputBoundary {

    private final GetTripsViewModel viewModel;

    public GetTripsPresenter(GetTripsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(GetTripsOutputData outputData) {

        viewModel.setTrips(outputData.getTrips());
        viewModel.setError("");

        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setTrips(java.util.Collections.emptyList());
        viewModel.setError(errorMessage);

        viewModel.firePropertyChanged();
    }
}
