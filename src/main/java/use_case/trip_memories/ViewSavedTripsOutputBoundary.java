package use_case.trip_memories;

import entity.Trip;
import java.util.List;

public interface ViewSavedTripsOutputBoundary {
  void prepareSuccessView(
      List<Trip> upcomingTrips,
      List<Trip> pastTrips);
  void prepareFailView(String error);
}
