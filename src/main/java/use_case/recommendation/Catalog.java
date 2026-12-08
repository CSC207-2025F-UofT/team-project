package use_case.recommendation;

import java.util.List;

import entity.WalkRoute;
import entity.Walker;

/**
 * Everything the recommendation use case needs, loaded in one call.
 *
 * @param walkers all users, with their saved routes resolved
 * @param routes all routes
 */
public record Catalog(List<Walker> walkers, List<WalkRoute> routes) {
}
