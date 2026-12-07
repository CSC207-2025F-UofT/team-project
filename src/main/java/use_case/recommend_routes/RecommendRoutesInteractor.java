package use_case.recommend_routes;

import entity.GeoPoint;
import entity.Walker;
import use_case.recommendation.RecommendationDataAccessInterface;
import use_case.recommendation.RecommendationInteractor;

import java.util.Optional;

// The Recommend Routes Interactor: the logged-in user's saved routes, plus the recommendation algorithms run for them.
// Popular routes are searched around the user's first saved route, or around UofT if they have none yet.
public class RecommendRoutesInteractor implements RecommendRoutesInputBoundary {

    private static final int LIMIT = 5;
    private static final double NEARBY_KM = 10.0;
    private static final GeoPoint DEFAULT_CENTER = new GeoPoint(43.6629, -79.3957);

    private final RecommendationInteractor recommendations;
    private final RecommendationDataAccessInterface dataAccess;
    private final RecommendRoutesOutputBoundary presenter;

    public RecommendRoutesInteractor(RecommendationInteractor recommendations,
                                     RecommendationDataAccessInterface dataAccess,
                                     RecommendRoutesOutputBoundary presenter) {
        this.recommendations = recommendations;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(String username) {
        try {
            final Optional<Walker> user = dataAccess.loadCatalog().walkers().stream()
                    .filter(walker -> walker.username().equals(username)).findFirst();
            if (user.isEmpty()) {
                presenter.prepareFailView("There is no user called " + username + ".");
            }
            else {
                final GeoPoint center = user.get().savedRoutes().isEmpty()
                        ? DEFAULT_CENTER : user.get().savedRoutes().get(0).center();
                presenter.prepareSuccessView(new RecommendRoutesOutputData(
                        user.get().savedRoutes(),
                        recommendations.recommendSimilarRoutes(user.get().id(), LIMIT),
                        recommendations.popularRoutesNear(center, NEARBY_KM, LIMIT),
                        recommendations.recommendSimilarWalkers(user.get().id(), LIMIT)));
            }
        }
        catch (RuntimeException e) {
            presenter.prepareFailView("Could not load recommendations: " + e.getMessage());
        }
    }
}
