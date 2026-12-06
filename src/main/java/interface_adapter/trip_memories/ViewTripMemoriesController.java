package interface_adapter.trip_memories;

import use_case.trip_memories.ViewTripMemoriesInputBoundary;
import use_case.trip_memories.ViewTripMemoriesInputData;

public class ViewTripMemoriesController {
  private final ViewTripMemoriesInputBoundary interactor;

  public ViewTripMemoriesController(
      ViewTripMemoriesInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String userId, String tripId) {
    interactor.execute(
        new ViewTripMemoriesInputData(
            userId,
            tripId
        )
    );
  }
}
