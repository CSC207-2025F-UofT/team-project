package use_case.recommendation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import entity.GeoPoint;
import entity.WalkRoute;
import entity.Walker;

/**
 * The recommendation use case: similar routes, similar users, and popular routes nearby.
 * It knows nothing about MongoDB; storage is reached through the data access interface.
 */
public class RecommendationInteractor {

    /** Routes whose centres are farther than this from the user's routes are not compared. */
    static final double PREFILTER_KM = 10.0;

    private final RecommendationDataAccessInterface dataAccess;
    private final RouteSimilarityStrategy routeSimilarity;
    private final WalkerSimilarity walkerSimilarity;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where to load data from and save recommendations to
     * @param routeSimilarity how to compare two routes
     */
    public RecommendationInteractor(RecommendationDataAccessInterface dataAccess,
                                    RouteSimilarityStrategy routeSimilarity) {
        this.dataAccess = dataAccess;
        this.routeSimilarity = routeSimilarity;
        this.walkerSimilarity = new WalkerSimilarity(routeSimilarity);
    }

    /**
     * Finds routes similar to the ones this user saved, and stores them.
     *
     * @param walkerId the user's id
     * @param limit the maximum number of routes to return
     * @return the best matches, highest score first
     */
    public List<ScoredRoute> recommendSimilarRoutes(String walkerId, int limit) {
        final Catalog catalog = dataAccess.loadCatalog();
        final Walker me = findWalker(catalog, walkerId);

        final List<ScoredRoute> scored = new ArrayList<>();
        if (!me.savedRoutes().isEmpty()) {
            final Set<String> mineIds = new HashSet<>();
            for (WalkRoute route : me.savedRoutes()) {
                mineIds.add(route.id());
            }
            for (WalkRoute candidate : catalog.routes()) {
                if (isCandidate(candidate, me, mineIds)) {
                    scored.add(new ScoredRoute(candidate, bestMatch(candidate, me.savedRoutes())));
                }
            }
        }
        final List<ScoredRoute> top = topRoutes(scored, limit);
        dataAccess.saveRouteRecommendations(walkerId, "similarRoutes", top);
        return top;
    }

    /**
     * Finds users with similar habits and routes, leaving out the user's friends, and stores them.
     *
     * @param walkerId the user's id
     * @param limit the maximum number of users to return
     * @return the best matches, highest score first
     */
    public List<ScoredWalker> recommendSimilarWalkers(String walkerId, int limit) {
        final Catalog catalog = dataAccess.loadCatalog();
        final Walker me = findWalker(catalog, walkerId);

        final List<ScoredWalker> scored = new ArrayList<>();
        for (Walker other : catalog.walkers()) {
            final boolean skip = other.id().equals(me.id())
                    || me.friendIds().contains(other.id())
                    || other.savedRoutes().isEmpty();
            if (!skip) {
                scored.add(new ScoredWalker(other, walkerSimilarity.score(me, other)));
            }
        }
        scored.sort(Comparator.comparingDouble(ScoredWalker::score).reversed());
        final List<ScoredWalker> top = new ArrayList<>(scored.subList(0,
                Math.min(limit, scored.size())));
        dataAccess.saveWalkerRecommendations(walkerId, top);
        return top;
    }

    /**
     * Finds the most completed routes whose centre is near a point.
     *
     * @param center the point to search around
     * @param maxKm the search radius in kilometres
     * @param limit the maximum number of routes to return
     * @return the routes, most completed first; the score is the completion count
     */
    public List<ScoredRoute> popularRoutesNear(GeoPoint center, double maxKm, int limit) {
        final List<ScoredRoute> nearby = new ArrayList<>();
        for (WalkRoute route : dataAccess.loadCatalog().routes()) {
            if (GeoMath.distanceKm(center, route.center()) <= maxKm) {
                nearby.add(new ScoredRoute(route, route.completionCount()));
            }
        }
        return topRoutes(nearby, limit);
    }

    private boolean isCandidate(WalkRoute candidate, Walker me, Set<String> mineIds) {
        if (mineIds.contains(candidate.id()) || me.id().equals(candidate.ownerId())) {
            return false;
        }
        for (WalkRoute mine : me.savedRoutes()) {
            if (GeoMath.distanceKm(candidate.center(), mine.center()) <= PREFILTER_KM) {
                return true;
            }
        }
        return false;
    }

    private double bestMatch(WalkRoute candidate, List<WalkRoute> mine) {
        double best = 0;
        for (WalkRoute route : mine) {
            best = Math.max(best, routeSimilarity.score(route, candidate));
        }
        return best;
    }

    private static List<ScoredRoute> topRoutes(List<ScoredRoute> scored, int limit) {
        scored.sort(Comparator.comparingDouble(ScoredRoute::score).reversed());
        return new ArrayList<>(scored.subList(0, Math.min(limit, scored.size())));
    }

    private static Walker findWalker(Catalog catalog, String walkerId) {
        for (Walker walker : catalog.walkers()) {
            if (walker.id().equals(walkerId)) {
                return walker;
            }
        }
        throw new IllegalArgumentException("No user with id " + walkerId);
    }
}
