package use_case.view_past_times;

public interface ViewPastTimesOutputBoundary {

    /** Show the past times matching the filters (possibly none). */
    void prepareSuccessView(ViewPastTimesOutputData outputData);

    void prepareFailView(String errorMessage);

    /** Show the Past Times screen, reset to the default filters with no times loaded. */
    void switchToPastTimesView();

    /** Show the logged-in screen. */
    void switchToLoggedInView();
}
