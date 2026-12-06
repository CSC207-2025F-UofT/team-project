package use_case.activity_scheduling;

import entity.Activity;
import entity.Trip;
import use_case.trip_management.TripGateway;

public class DeleteActivityInteractor
        implements DeleteActivityInputBoundary {

    private final ActivityGateway activityGateway;
    private final TripGateway tripGateway;
    private final DeleteActivityOutputBoundary presenter;

    public DeleteActivityInteractor(
            ActivityGateway activityGateway,
            TripGateway tripGateway,
            DeleteActivityOutputBoundary presenter) {

        this.activityGateway = activityGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteActivityInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getActivityId() == null
                || inputData.getActivityId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid activity or user information.");
            return;
        }

        final Activity activity;
        final Trip trip;

        try {
            activity = activityGateway.findById(
                    inputData.getActivityId());

            if (activity == null) {
                presenter.prepareFailView("Activity not found.");
                return;
            }

            trip = tripGateway.findById(activity.getTripId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load activity.");
            return;
        }

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot modify another user's trip.");
            return;
        }

        try {
            activityGateway.delete(activity.getActivityId());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to delete activity.");
            return;
        }

        presenter.prepareSuccessView(
                "Activity deleted successfully!");
    }
}
