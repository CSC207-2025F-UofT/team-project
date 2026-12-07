package usecase.schedulersettings;

/** Storage for the schedule generator's form values. */
public interface SchedulerSettingsDataAccessInterface {
  /**
   * Loads the saved form values.
   *
   * @return the saved values, or null if they have never been saved
   */
  SchedulerSettings loadSettings();

  /**
   * Saves the form values, replacing any saved before.
   *
   * @param settings the values to save
   */
  void saveSettings(SchedulerSettings settings);
}
