package use_case.load_scramble;

/** Used to display relevant LoadScramble view (based on whether scramble has been solved today) */
public interface LoadScrambleOutputBoundary {

    /** The user has not solved this puzzle today; show the scramble. */
    void prepareScrambleView(LoadScrambleOutputData outputData);

    /** The user already solved this puzzle today, so show "Already Solved" and their time. */
    void prepareAlreadySolvedView(LoadScrambleOutputData outputData);

    void prepareFailView(String errorMessage);

    /** Show the Daily Scramble screen, reset so that nothing is selected. */
    void switchToDailyScrambleView();

    /** Show the logged-in screen. */
    void switchToLoggedInView();

}