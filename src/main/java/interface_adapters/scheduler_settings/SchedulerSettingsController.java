package interface_adapters.scheduler_settings;

// Asks the settings interactor to put the last successful Generate's values back on the form.

import use_case.scheduler_settings.SchedulerSettingsInputBoundary;

public class SchedulerSettingsController {

    private final SchedulerSettingsInputBoundary interactor;

    public SchedulerSettingsController(SchedulerSettingsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void loadSettings() {
        interactor.loadSettings();
    }
}
