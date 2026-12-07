package use_case.load_scramble;

/** Used for loading the daily scramble for a selected puzzle. */
public interface LoadScrambleInputBoundary {
    void execute(LoadScrambleInputData inputData);

    /** Opens the Daily Scramble screen, with nothing selected. */
    void switchToDailyScrambleView();

    /** Leaves the Daily Scramble screen and goes back to the logged-in screen. */
    void switchToLoggedInView();
}
