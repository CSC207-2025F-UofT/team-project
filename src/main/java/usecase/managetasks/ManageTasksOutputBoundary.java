package usecase.managetasks;

public interface ManageTasksOutputBoundary {
  void prepareSuccessView(ManageTasksOutputData output);

  void prepareFailView(String errorMessage);
}
