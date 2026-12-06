package use_case.trip_memories;

import entity.Trip;
import use_case.trip_management.TripGateway;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ViewSavedTripsInteractor implements ViewSavedTripsInputBoundary {
  private final TripGateway tripGateway;
  private final ViewSavedTripsOutputBoundary presenter;
  private final Clock clock;

  public ViewSavedTripsInteractor(
      TripGateway tripGateway,
      ViewSavedTripsOutputBoundary presenter) {
    this(tripGateway, presenter, Clock.systemDefaultZone());
  }

  public ViewSavedTripsInteractor(
      TripGateway tripGateway,
      ViewSavedTripsOutputBoundary presenter,
      Clock clock) {

    this.tripGateway = tripGateway;
    this.presenter = presenter;
    this.clock = clock;
  }

  @Override
  public void execute(ViewSavedTripsInputData inputData) {

    if (inputData == null
        || inputData.getUserId() == null
        || inputData.getUserId().trim().isEmpty()) {
      presenter.prepareFailView("Please log in first.");
      return;
    }

    String userId = inputData.getUserId();
    LocalDate today = LocalDate.now(clock);

    List<Trip> allTrips;

    try {
      allTrips = tripGateway.findByUserId(userId);
    } catch (RuntimeException e) {
      presenter.prepareFailView("Unable to load saved trips.");
      return;
    }

    if (allTrips == null) {
      presenter.prepareFailView("Unable to load saved trips.");
      return;
    }

    List<Trip> upcoming = new ArrayList<>();
    List<Trip> past = new ArrayList<>();

    for (Trip trip : allTrips) {

      if (trip == null
          || !userId.equals(trip.getUserId())) {
        continue;
      }

      if (trip.getEndDate().isBefore(today)) {
        past.add(trip);
      } else {
        upcoming.add(trip);
      }
    }

    // Active trips first, then future trips
    // in order of their starting dates.
    upcoming.sort(Comparator.comparing(Trip::getStartDate));

    // Most recently completed trips first.
    past.sort(
        Comparator.comparing(
            Trip::getEndDate).reversed());
    presenter.prepareSuccessView(upcoming, past);
  }
}
