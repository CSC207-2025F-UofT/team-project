package use_case.trip_management;

import entity.Trip;

public class UpdateTripInteractor
        implements UpdateTripInputBoundary {

    private final TripGateway tripGateway;
    private final UpdateTripOutputBoundary presenter;

    public UpdateTripInteractor(
            TripGateway tripGateway,
            UpdateTripOutputBoundary presenter) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(UpdateTripInputData inputData) {

        if (inputData == null
                || inputData.getTripId() == null
                || inputData.getTripId().trim().isEmpty()
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid trip information.");
            return;
        }

        final Trip existingTrip;

        try {
            existingTrip = tripGateway.findById(
                    inputData.getTripId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load the trip.");
            return;
        }

        if (existingTrip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!existingTrip.getUserId().equals(
                inputData.getUserId())) {

            presenter.prepareFailView(
                    "You cannot edit another user's trip.");
            return;
        }

        // Keep the original Trip ID and owner.
        final Trip updatedTrip;

        try {
            updatedTrip = new Trip(
                    existingTrip.getTripId(),
                    existingTrip.getUserId(),
                    inputData.getDestination(),
                    inputData.getStartDate(),
                    inputData.getEndDate()
            );

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        try {
            tripGateway.save(updatedTrip);

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to update the trip.");
            return;
        }

        presenter.prepareSuccessView(
                "Trip updated successfully!");
    }
}
