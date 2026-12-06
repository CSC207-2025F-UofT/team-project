package use_case.trip_management;

import entity.Trip;
import java.util.List;

public class GetTripsInteractor implements GetTripsInputBoundary {

    private final TripGateway tripGateway;
    private final GetTripsOutputBoundary presenter;

    public GetTripsInteractor(
            TripGateway tripGateway,
            GetTripsOutputBoundary presenter) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            presenter.prepareFailView("Invalid user ID.");
            return;
        }

        final List<Trip> trips;

        try {
            trips = tripGateway.findByUserId(userId);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Unable to load trips.");
            return;
        }

        GetTripsOutputData outputData =
                new GetTripsOutputData(trips);

        presenter.prepareSuccessView(outputData);
    }
}
