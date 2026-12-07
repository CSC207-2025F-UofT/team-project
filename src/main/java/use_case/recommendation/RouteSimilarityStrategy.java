package use_case.recommendation;

import entity.WalkRoute;

/**
 * Strategy pattern: one way of scoring how alike two routes are. New metrics can be added by
 * writing a new implementation, without changing the interactor (Open/Closed Principle).
 */
@FunctionalInterface
public interface RouteSimilarityStrategy {

    /**
     * Scores two routes.
     *
     * @param first a route
     * @param second another route
     * @return a score where higher means more similar
     */
    double score(WalkRoute first, WalkRoute second);
}
