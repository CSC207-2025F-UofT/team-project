package usecase.managetasks;

/** How the to-do list use case reports results. The presenter implements this. */
public interface ManageTasksOutputBoundary {
  /**
   * Shows the updated task list.
   *
   * @param output the tasks and their total estimated time
   */
  void prepareSuccessView(ManageTasksOutputData output);

  /**
   * Shows an error message, leaving the list as it was.
   *
   * @param errorMessage what went wrong, in words the student can read
   */
  void prepareFailView(String errorMessage);
}
