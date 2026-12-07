package usecase.editevents;

public interface EditEventsOutputBoundary {
  void prepareSuccessView(EditEventsOutputData output);

  void prepareFailView(String errorMessage);
}
