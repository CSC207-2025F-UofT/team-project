package use_case.activity_scheduling;

import entity.Activity;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.util.Comparator;
import java.util.List;

public class GetActivitiesInteractor
        implements GetActivitiesInputBoundary {

    private final ActivityGateway activityGateway;
    private final TripGateway tripGateway;
    private final GetActivitiesOutputBoundary presenter;

    public GetActivitiesInteractor(
            ActivityGateway activityGateway,
            TripGateway tripGateway,
            GetActivitiesOutputBoundary presenter) {

        this.activityGateway = activityGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(GetActivitiesInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getTripId() == null
                || inputData.getTripId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid user or trip information.");
            return;
        }

        final Trip trip;

        try {
            trip = tripGateway.findById(
                    inputData.getTripId());
        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load trip.");
            return;
        }

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot access another user's trip.");
            return;
        }

        final List<Activity> activities;

        try {
            activities = activityGateway.findByTripId(
                    inputData.getTripId());

            activities.sort(
                    Comparator.comparing(Activity::getDate)
                            .thenComparing(Activity::getStartTime)
                            .thenComparing(Activity::getActivityId)
            );

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load activities.");
            return;
        }

        presenter.prepareSuccessView(
                new GetActivitiesOutputData(activities));
    }
}
