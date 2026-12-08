package use_case.recommend_routes;

import entity.WalkRoute;
import use_case.recommendation.ScoredRoute;
import use_case.recommendation.ScoredWalker;

import java.util.List;

// The Output Data for the Recommend Routes Use Case: the user's own routes, routes like them, popular routes near
// them, and hikers who walk like the user (with their routes).
public class RecommendRoutesOutputData {

    private final List<WalkRoute> yourRoutes;
    private final List<ScoredRoute> similarRoutes;
    private final List<ScoredRoute> popularRoutes;
    private final List<ScoredWalker> similarWalkers;

    public RecommendRoutesOutputData(List<WalkRoute> yourRoutes, List<ScoredRoute> similarRoutes,
                                     List<ScoredRoute> popularRoutes, List<ScoredWalker> similarWalkers) {
        this.yourRoutes = yourRoutes;
        this.similarRoutes = similarRoutes;
        this.popularRoutes = popularRoutes;
        this.similarWalkers = similarWalkers;
    }

    public List<WalkRoute> getYourRoutes() {
        return yourRoutes;
    }

    // Best match first; the score is the similarity, from 0 to 1.
    public List<ScoredRoute> getSimilarRoutes() {
        return similarRoutes;
    }

    // Most completed first; the score is the completion count.
    public List<ScoredRoute> getPopularRoutes() {
        return popularRoutes;
    }

    // Most similar first; the score is about 0 to 1 (60% shared routes, 40% walking habits).
    public List<ScoredWalker> getSimilarWalkers() {
        return similarWalkers;
    }
}
