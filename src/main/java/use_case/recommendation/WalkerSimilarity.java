package use_case.recommendation;

import java.util.List;

import entity.WalkRoute;
import entity.Walker;

/**
 * Scores how alike two users are: 60% similarity of the routes they saved, 40% similarity of
 * their walking habits (pace, typical route length, number of routes).
 */
public class WalkerSimilarity {

    private static final double ROUTE_WEIGHT = 0.6;
    private static final double HABIT_WEIGHT = 0.4;
    private static final double PACE_SCALE = 15.0;
    private static final double LENGTH_SCALE = 10.0;
    private static final double COUNT_SCALE = 20.0;

    private final RouteSimilarityStrategy routeSimilarity;

    /**
     * Creates the scorer.
     *
     * @param routeSimilarity how to compare two routes
     */
    public WalkerSimilarity(RouteSimilarityStrategy routeSimilarity) {
        this.routeSimilarity = routeSimilarity;
    }

    /**
     * Scores two users.
     *
     * @param a a user
     * @param b another user
     * @return a score where higher means more similar
     */
    public double score(Walker a, Walker b) {
        return ROUTE_WEIGHT * routeSetSimilarity(a.savedRoutes(), b.savedRoutes())
                + HABIT_WEIGHT * cosine(habits(a), habits(b));
    }

    /** Average best-match score of each set against the other, in both directions. */
    private double routeSetSimilarity(List<WalkRoute> a, List<WalkRoute> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        return (averageBestMatch(a, b) + averageBestMatch(b, a)) / 2.0;
    }

    private double averageBestMatch(List<WalkRoute> from, List<WalkRoute> to) {
        double sum = 0;
        for (WalkRoute route : from) {
            double best = 0;
            for (WalkRoute other : to) {
                best = Math.max(best, routeSimilarity.score(route, other));
            }
            sum += best;
        }
        return sum / from.size();
    }

    /** Pace (min/km), average route length (km) and route count, each scaled to about 0..1. */
    static double[] habits(Walker walker) {
        double km = 0;
        double seconds = 0;
        for (WalkRoute route : walker.savedRoutes()) {
            km += GeoMath.lengthKm(route.points());
            seconds += route.durationSeconds();
        }
        final int count = walker.savedRoutes().size();
        final double pace = km > 0 ? seconds / 60.0 / km : 0;
        final double averageKm = count == 0 ? 0 : km / count;
        return new double[] {pace / PACE_SCALE, averageKm / LENGTH_SCALE, count / COUNT_SCALE};
    }

    static double cosine(double[] a, double[] b) {
        double dot = 0;
        double normA = 0;
        double normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
