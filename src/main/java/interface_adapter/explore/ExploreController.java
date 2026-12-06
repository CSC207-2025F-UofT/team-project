package interface_adapter.explore;

import use_case.explore.ExploreInputBoundary;

/**
 * Controller for the Explore Use Case.
 */
public class ExploreController {

    private final ExploreInputBoundary exploreInteractor;

    /**
     * Creates an ExploreController with given interactor.
     * @param exploreInteractor The interactor for the Explore Use Case.
     */
    public ExploreController(ExploreInputBoundary exploreInteractor) {
        this.exploreInteractor = exploreInteractor;
    }

    /**
     * Executes the Explore Use Case, loading the latest photos every time the page is opened.
     */
    public void execute() {
        exploreInteractor.execute();
    }
}
