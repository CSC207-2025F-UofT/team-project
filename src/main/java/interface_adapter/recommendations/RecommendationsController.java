package interface_adapter.recommendations;

import use_case.recommend_routes.RecommendRoutesInputBoundary;

// The Controller for the Recommend Routes Use Case.
public class RecommendationsController {

    private final RecommendRoutesInputBoundary recommendRoutesInteractor;

    public RecommendationsController(RecommendRoutesInputBoundary recommendRoutesInteractor) {
        this.recommendRoutesInteractor = recommendRoutesInteractor;
    }

    // Loads recommendations for the user; slow (database), so call it off the Swing thread.
    public void execute(String username) {
        recommendRoutesInteractor.execute(username);
    }
}
