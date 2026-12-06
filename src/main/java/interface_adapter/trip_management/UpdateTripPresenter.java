package interface_adapter.trip_management;

import use_case.trip_management.UpdateTripOutputBoundary;

public class UpdateTripPresenter
        implements UpdateTripOutputBoundary {

    private final GetTripsViewModel viewModel;

    public UpdateTripPresenter(GetTripsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String message) {
        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
