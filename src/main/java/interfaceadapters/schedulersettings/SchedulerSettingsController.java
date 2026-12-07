package interfaceadapters.schedulersettings;

import usecase.schedulersettings.SchedulerSettingsInputBoundary;

/** Asks the settings use case to put the last successful Generate's values back on the form. */
public class SchedulerSettingsController {

  private final SchedulerSettingsInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public SchedulerSettingsController(SchedulerSettingsInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Fills the generator form with the saved values, if there are any. */
  public void loadSettings() {
    interactor.loadSettings();
  }
}
