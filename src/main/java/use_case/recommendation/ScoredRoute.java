package use_case.recommendation;

import entity.WalkRoute;

/**
 * A recommended route and how strongly it is recommended.
 *
 * @param route the route
 * @param score the similarity score, or the completion count for popular routes
 */
public record ScoredRoute(WalkRoute route, double score) {
}
