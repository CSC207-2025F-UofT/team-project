package usecase.schedulersettings;

/**
 * Fills the schedule generator's form with the values from the last successful Generate, so they
 * are still there the next time the app opens.
 *
 * <p>Saving happens in {@link usecase.scheduler.SchedulerInteractor}; this class only loads.
 */
public class SchedulerSettingsInteractor implements SchedulerSettingsInputBoundary {

  private final SchedulerSettingsDataAccessInterface settingsDataAccess;
  private final SchedulerSettingsOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param settingsDataAccess where the form values are stored
   * @param presenter where the loaded values are sent
   */
  public SchedulerSettingsInteractor(
      SchedulerSettingsDataAccessInterface settingsDataAccess,
      SchedulerSettingsOutputBoundary presenter) {
    this.settingsDataAccess = settingsDataAccess;
    this.presenter = presenter;
  }

  @Override
  public void loadSettings() {
    SchedulerSettings saved = settingsDataAccess.loadSettings();
    if (saved != null) {
      presenter.prepareSettingsView(saved);
    }
  }
}
