package data.product.filter;

import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

/**
 * Strategy: one browse filter that knows how to add its own condition to a product query.
 * {@link data.product.CosmosDataBase} applies every filter it was given, so a new kind of filter is added
 * by writing a new implementation and wiring it in {@code AppBuilder}, without editing
 * {@code CosmosDataBase}.
 */
public interface ProductFilter {
    /**
     * Adds this filter's condition to the query, or does nothing if the user left it unset.
     * Conditions must be added through the builder's {@code where...} methods so values are
     * bound as parameters.
     * @param filters the user's browse filters
     * @param query the query being built
     */
    void apply(BrowseFilters filters, ProductQueryBuilder query);
}
