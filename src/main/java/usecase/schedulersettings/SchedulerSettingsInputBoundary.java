package usecase.schedulersettings;

/** Loads the schedule generator's saved form values. */
public interface SchedulerSettingsInputBoundary {
  /**
   * Shows the saved form values, if there are any.
   *
   * <p>They are saved by the scheduler use case after a successful Generate.
   */
  void loadSettings();
}
