package use_case.activity_scheduling;

import entity.Activity;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.time.LocalDate;
import java.util.UUID;

public class CreateActivityInteractor
        implements CreateActivityInputBoundary {

    private final ActivityGateway activityGateway;
    private final TripGateway tripGateway;
    private final CreateActivityOutputBoundary presenter;

    public CreateActivityInteractor(
            ActivityGateway activityGateway,
            TripGateway tripGateway,
            CreateActivityOutputBoundary presenter) {

        this.activityGateway = activityGateway;
        this.tripGateway = tripGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreateActivityInputData inputData) {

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
                    "You cannot modify another user's trip.");
            return;
        }

        LocalDate activityDate = inputData.getDate();

        if (activityDate == null) {
            presenter.prepareFailView(
                    "Activity date cannot be null.");
            return;
        }

        if (activityDate.isBefore(trip.getStartDate())
                || activityDate.isAfter(trip.getEndDate())) {

            presenter.prepareFailView(
                    "Activity date must be within the trip dates.");
            return;
        }

        final Activity activity;

        try {
            activity = new Activity(
                    UUID.randomUUID().toString(),
                    inputData.getTripId(),
                    inputData.getName(),
                    activityDate,
                    inputData.getStartTime(),
                    inputData.getEndTime(),
                    inputData.getLocation(),
                    inputData.getDescription()
            );

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        try {
            activityGateway.save(activity);

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to save activity.");
            return;
        }

        presenter.prepareSuccessView(
                new CreateActivityOutputData(
                        activity.getActivityId(),
                        activity.getTripId(),
                        activity.getName()
                )
        );
    }
}
