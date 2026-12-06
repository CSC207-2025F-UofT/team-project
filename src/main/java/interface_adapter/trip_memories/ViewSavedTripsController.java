package interface_adapter.trip_memories;

import use_case.trip_memories.ViewSavedTripsInputBoundary;
import use_case.trip_memories.ViewSavedTripsInputData;

public class ViewSavedTripsController {
  private final ViewSavedTripsInputBoundary interactor;

  public ViewSavedTripsController(
      ViewSavedTripsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String userId) {

    interactor.execute(
        new ViewSavedTripsInputData(userId)
    );
  }
}
