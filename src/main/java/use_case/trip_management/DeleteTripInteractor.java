package use_case.trip_management;

import entity.Trip;
import entity.PackingItem;
import use_case.packing_checklist.PackingGateway;

import java.util.ArrayList;
import java.util.List;

public class DeleteTripInteractor
        implements DeleteTripInputBoundary {

    private final TripGateway tripGateway;
    private final DeleteTripOutputBoundary presenter;
    private final PackingGateway packingGateway;

    // Keep compatibility with existing US1 tests/demo.
    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter) {

        this(tripGateway, presenter, null);
    }

    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter,
            PackingGateway packingGateway) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
        this.packingGateway = packingGateway;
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

        String tripId = inputData.getTripId();

        final Trip trip;

        try {
            trip = tripGateway.findById(tripId);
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

        // Save copies for possible recovery.
        List<PackingItem> backup = new ArrayList<>();

        if (packingGateway != null) {
            try {
                backup = packingGateway.findByTripId(tripId);
            } catch (RuntimeException e) {
                presenter.prepareFailView(
                        "Unable to read packing items.");
                return;
            }
        }

        // Delete packing items first.
        if (packingGateway != null) {
            try {
                packingGateway.deleteByTripId(tripId);
            } catch (RuntimeException e) {
                presenter.prepareFailView(
                        "Unable to delete packing items.");
                return;
            }
        }

        // Delete the trip.
        try {
            tripGateway.delete(tripId);

        } catch (RuntimeException e) {

            // Attempt to restore packing data.
            if (packingGateway != null) {
                try {
                    for (PackingItem item : backup) {
                        packingGateway.save(item);
                    }
                } catch (RuntimeException restoreError) {
                    presenter.prepareFailView(
                            "Trip deletion failed. "
                                    + "Packing data recovery also failed.");
                    return;
                }
            }

            presenter.prepareFailView(
                    "Unable to delete the trip.");
            return;
        }

        presenter.prepareSuccessView(
                "Trip deleted successfully!");
    }
}
