package interface_adapter.browse;

import use_case.browse.BrowseInputBoundary;

public class BrowseController {

    private final BrowseInputBoundary interactor;

    public BrowseController(
            BrowseInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void refresh() {
        interactor.refresh();
    }

    /**
     * Forwards the request to clear saved quizzes.
     */
    public void clearQuizzes() {
        interactor.clearQuizzes();
    }

    /**
     * Forwards the request to clear attempt history.
     */
    public void clearHistory() {
        interactor.clearHistory();
    }
}