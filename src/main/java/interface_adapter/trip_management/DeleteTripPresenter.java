package interface_adapter.trip_management;

import use_case.trip_management.DeleteTripOutputBoundary;

public class DeleteTripPresenter
        implements DeleteTripOutputBoundary {

    private final GetTripsViewModel viewModel;

    public DeleteTripPresenter(GetTripsViewModel viewModel) {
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
