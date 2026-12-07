package use_case.recommendation;

import java.util.List;

/**
 * What the recommendation use case needs from storage. The use case depends on this interface;
 * the database implements it, so dependencies point inward (Dependency Inversion Principle).
 */
public interface RecommendationDataAccessInterface {

    /**
     * Loads all users and routes.
     *
     * @return the catalog
     */
    Catalog loadCatalog();

    /**
     * Stores route recommendations for a user, replacing any of the same type.
     *
     * @param walkerId the user's id
     * @param type the kind of recommendation, such as "similarRoutes"
     * @param items the recommended routes, best first
     */
    void saveRouteRecommendations(String walkerId, String type, List<ScoredRoute> items);

    /**
     * Stores user recommendations for a user, replacing any previous ones.
     *
     * @param walkerId the user's id
     * @param items the recommended users, best first
     */
    void saveWalkerRecommendations(String walkerId, List<ScoredWalker> items);
}
