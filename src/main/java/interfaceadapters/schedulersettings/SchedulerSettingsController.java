package interfaceadapters.schedulersettings;

// Asks the settings interactor to put the last successful Generate's values back on the form.

import usecase.schedulersettings.SchedulerSettingsInputBoundary;

public class SchedulerSettingsController {

  private final SchedulerSettingsInputBoundary interactor;

  public SchedulerSettingsController(SchedulerSettingsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void loadSettings() {
    interactor.loadSettings();
  }
}
