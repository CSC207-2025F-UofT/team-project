package use_case.scheduler_settings;

// Fills the schedule generator's form with the values from the last successful Generate,
// so they are still there the next time the app opens. Saving happens in SchedulerInteractor.

public class SchedulerSettingsInteractor implements SchedulerSettingsInputBoundary {

    private final SchedulerSettingsDataAccessInterface settingsDataAccess;
    private final SchedulerSettingsOutputBoundary presenter;

    public SchedulerSettingsInteractor(SchedulerSettingsDataAccessInterface settingsDataAccess,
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
