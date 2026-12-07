package usecase.schedulersettings;

/** How the scheduler settings use case reports the loaded values. The presenter implements this. */
public interface SchedulerSettingsOutputBoundary {
  /**
   * Fills the form with the saved values.
   *
   * @param settings the saved values; individual fields may be null
   */
  void prepareSettingsView(SchedulerSettings settings);
}
