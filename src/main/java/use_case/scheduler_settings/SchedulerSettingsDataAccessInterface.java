package use_case.scheduler_settings;

public interface SchedulerSettingsDataAccessInterface {
    // Returns the saved form values, or null if they have never been saved.
    SchedulerSettings loadSettings();

    // Replaces the saved form values.
    void saveSettings(SchedulerSettings settings);
}
