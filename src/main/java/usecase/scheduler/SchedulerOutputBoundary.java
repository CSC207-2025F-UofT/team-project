package usecase.scheduler;

/** How the schedule generator reports results. The presenter implements this. */
public interface SchedulerOutputBoundary {
  /**
   * Shows the new schedule.
   *
   * @param output the blocks, the tasks that did not fit, and a status message
   */
  void prepareSuccessView(SchedulerOutputData output);

  /**
   * Shows an error message. No schedule is saved.
   *
   * @param errorMessage what went wrong, in words the student can read
   */
  void prepareFailView(String errorMessage);
}
