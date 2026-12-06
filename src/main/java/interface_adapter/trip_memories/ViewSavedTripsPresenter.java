package interface_adapter.trip_memories;

import entity.Trip;
import use_case.trip_memories.ViewSavedTripsOutputBoundary;
import java.util.List;

public class ViewSavedTripsPresenter implements ViewSavedTripsOutputBoundary{
  private final ViewSavedTripsViewModel viewModel;

  public ViewSavedTripsPresenter(
      ViewSavedTripsViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(
      List<Trip> upcomingTrips,
      List<Trip> pastTrips) {
    viewModel.setTrips(upcomingTrips, pastTrips);
  }

  @Override
  public void prepareFailView(String error) {
    viewModel.setError(error);
  }
}
