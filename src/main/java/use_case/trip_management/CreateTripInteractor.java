package use_case.trip_management;

import entity.Trip;

import java.util.UUID;

public class CreateTripInteractor implements CreateTripInputBoundary {

    private final TripGateway tripGateway;
    private final CreateTripOutputBoundary presenter;

    public CreateTripInteractor(
            TripGateway tripGateway,
            CreateTripOutputBoundary presenter) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreateTripInputData inputData) {

        if (inputData == null) {
            presenter.prepareFailView("Invalid trip information.");
            return;
        }

        try {
            // Generate a unique ID for the new trip.
            String tripId = UUID.randomUUID().toString();

            // Create and validate the Trip entity.
            Trip trip = new Trip(
                    tripId,
                    inputData.getUserId(),
                    inputData.getDestination(),
                    inputData.getStartDate(),
                    inputData.getEndDate()
            );

            // Save the trip.
            tripGateway.save(trip);

            // Prepare the successful result.
            CreateTripOutputData outputData =
                    new CreateTripOutputData(
                            trip.getTripId(),
                            trip.getDestination(),
                            trip.getStartDate(),
                            trip.getEndDate()
                    );

            presenter.prepareSuccessView(outputData);

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());

        } catch (RuntimeException e) {
            presenter.prepareFailView("Unable to save the trip.");
        }
    }
}
