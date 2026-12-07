package use_case.trip_memories;

public interface ViewTripMemoriesOutputBoundary {
  void prepareSuccessView(ViewTripMemoriesOutputData outputData);
  void prepareFailView(String error);
}
