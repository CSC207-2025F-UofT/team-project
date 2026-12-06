package use_case.trip_management;

import entity.Activity;
import entity.PackingItem;
import entity.Trip;
import use_case.activity_scheduling.ActivityGateway;
import use_case.packing_checklist.PackingGateway;

import java.util.ArrayList;
import java.util.List;

public class DeleteTripInteractor
        implements DeleteTripInputBoundary {

    private final TripGateway tripGateway;
    private final DeleteTripOutputBoundary presenter;
    private final PackingGateway packingGateway;
    private final ActivityGateway activityGateway;

    // Compatibility with the original US1.
    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter) {

        this(tripGateway, presenter, null, null);
    }

    // Compatibility with US2.
    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter,
            PackingGateway packingGateway) {

        this(tripGateway, presenter, packingGateway, null);
    }

    // US4: Trip, Packing and Activity integration.
    public DeleteTripInteractor(
            TripGateway tripGateway,
            DeleteTripOutputBoundary presenter,
            PackingGateway packingGateway,
            ActivityGateway activityGateway) {

        this.tripGateway = tripGateway;
        this.presenter = presenter;
        this.packingGateway = packingGateway;
        this.activityGateway = activityGateway;
    }

    @Override
    public void execute(DeleteTripInputData inputData) {

        if (inputData == null
                || inputData.getTripId() == null
                || inputData.getTripId().trim().isEmpty()
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid trip information.");
            return;
        }

        String tripId = inputData.getTripId();
        Trip trip;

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

        List<PackingItem> packingBackup = new ArrayList<>();
        List<Activity> activityBackup = new ArrayList<>();

        try {
            // Backup records before deleting anything.
            if (packingGateway != null) {
                packingBackup.addAll(
                        packingGateway.findByTripId(tripId));
            }

            if (activityGateway != null) {
                activityBackup.addAll(
                        activityGateway.findByTripId(tripId));
            }

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load related trip data.");
            return;
        }

        try {
            if (packingGateway != null) {
                packingGateway.deleteByTripId(tripId);
            }

            if (activityGateway != null) {
                activityGateway.deleteByTripId(tripId);
            }

            tripGateway.delete(tripId);

        } catch (RuntimeException e) {

            // Best-effort restoration of related records.
            try {
                if (packingGateway != null) {
                    for (PackingItem item : packingBackup) {
                        packingGateway.save(item);
                    }
                }

                if (activityGateway != null) {
                    for (Activity activity : activityBackup) {
                        activityGateway.save(activity);
                    }
                }

            } catch (RuntimeException recoveryError) {
                presenter.prepareFailView(
                        "Trip deletion failed and related "
                                + "data recovery was incomplete.");
                return;
            }

            presenter.prepareFailView(
                    "Unable to delete the trip.");
            return;
        }

        presenter.prepareSuccessView(
                "Trip deleted successfully!");
    }
}
