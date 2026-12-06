package use_case.packing_progress;

public interface TogglePackingStatusOutputBoundary {
  void prepareSuccessView(String message);
  void prepareFailView(String error);
}
