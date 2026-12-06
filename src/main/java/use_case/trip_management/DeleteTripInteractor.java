package use_case.trip_management;

import entity.Trip;

public class DeleteTripInteractor implements DeleteTripInputBoundary {

    private final TripGateway tripGateway;
    private final DeleteTripOutputBoundary presenter;

    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteTripInputData inputData) {

        if (inputData == null
                || inputData.getTripId() == null
                || inputData.getUserId() == null
                || inputData.getTripId().trim().isEmpty()
                || inputData.getUserId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid trip information.");
            return;
        }

        final Trip trip;

        try {
            trip = tripGateway.findById(inputData.getTripId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to find the trip.");
            return;
        }

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot delete another user's trip.");
            return;
        }

        try {
            tripGateway.delete(inputData.getTripId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to delete the trip.");
            return;
        }

        presenter.prepareSuccessView(
                "Trip deleted successfully!");
    }
}
