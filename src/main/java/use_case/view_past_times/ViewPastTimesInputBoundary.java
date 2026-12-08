package use_case.view_past_times;

public interface ViewPastTimesInputBoundary {
    void execute(ViewPastTimesInputData inputData);

    /** Opens the Past Times screen and loads the user's times with the default filters. */
    void switchToPastTimesView();

    /** Leaves the Past Times screen and goes back to the logged-in screen. */
    void switchToLoggedInView();
}
