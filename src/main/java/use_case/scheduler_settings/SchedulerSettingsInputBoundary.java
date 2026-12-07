package use_case.scheduler_settings;

public interface SchedulerSettingsInputBoundary {
    // Shows the saved form values, if there are any.
    // (They are saved by the scheduler use case after a successful Generate.)
    void loadSettings();
}
