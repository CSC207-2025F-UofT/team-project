package data.product.ranking;

import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

/**
 * Strategy: one way of ordering browse results by similarity to what the user asked for.
 *
 * <p>A Cosmos query can order by only one vector, so {@link data.product.CosmosDataBase} is
 * given its rankings in priority order and uses the first one that {@link #appliesTo applies}.
 * When none applies, products come back in no particular order. A new way of ranking is added
 * by writing a new implementation and listing it in {@code AppBuilder}.
 */
public interface ProductRanking {
    /**
     * Whether the user's filters ask for this ranking.
     * @param filters the user's browse filters
     * @return true if this ranking should order the results
     */
    boolean appliesTo(BrowseFilters filters);

    /**
     * Makes the query return the most similar products first, through
     * {@link ProductQueryBuilder#nearest}. Only called when {@link #appliesTo} is true.
     * @param filters the user's browse filters
     * @param query the query being built
     */
    void apply(BrowseFilters filters, ProductQueryBuilder query);
}
