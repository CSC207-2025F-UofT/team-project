package use_case.logged_in;

/**
 * Output boundary for the logged-in screen's navigation.
 */
public interface LoggedInOutputBoundary {

    /**
     * Switches to the user's graph view.
     */
    void switchToUserViewGraphView();

    /**
     * Switches to the cognitive test selection view.
     */
    void switchToTestSelectionView();

    /**
     * Switches to the productivity input view.
     */
    void switchToProductivityInputView();

    /**
     * Switches to the mood input view.
     */
    void switchToMoodInputView();
}
