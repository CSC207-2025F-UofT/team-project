package use_case.recommendation;

import entity.Walker;

/**
 * A recommended user and how similar they are.
 *
 * @param walker the user
 * @param score the similarity score
 */
public record ScoredWalker(Walker walker, double score) {
}
