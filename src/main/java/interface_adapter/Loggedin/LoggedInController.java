package interface_adapter.Loggedin;

import use_case.logged_in.LoggedInInputBoundary;

/**
 * The controller for the logged-in screen's navigation.
 */
public class LoggedInController {
    private final LoggedInInputBoundary loggedInInteractor;

    public LoggedInController(LoggedInInputBoundary loggedInInteractor) {
        this.loggedInInteractor = loggedInInteractor;
    }

    /**
     * Switches to the user's graph view.
     */
    public void switchToUserViewGraphView() {
        loggedInInteractor.switchToUserViewGraphView();
    }

    /**
     * Switches to the cognitive test selection view.
     */
    public void switchToTestSelectionView() {
        loggedInInteractor.switchToTestSelectionView();
    }

    /**
     * Switches to the productivity input view.
     */
    public void switchToProductivityInputView() {
        loggedInInteractor.switchToProductivityInputView();
    }

    /**
     * Switches to the mood input view.
     */
    public void switchToMoodInputView() {
        loggedInInteractor.switchToMoodInputView();
    }
}
