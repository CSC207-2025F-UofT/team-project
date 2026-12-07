package usecase.scheduler;

/**
 * What the schedule generator (use case 3) can do. The controller calls this; the interactor
 * implements it.
 */
public interface SchedulerInputBoundary {
  /**
   * Builds a new schedule from the saved tasks and events, replacing the old one.
   *
   * @param input the values from the generator form
   */
  void generateSchedule(SchedulerInputData input);
}
