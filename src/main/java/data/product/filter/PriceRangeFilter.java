package data.product.filter;

import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

/**
 * Strategy: keeps products with at least one offer priced within the chosen range.
 * Either end of the range may be left open.
 */
public final class PriceRangeFilter implements ProductFilter {
    @Override
    public void apply(BrowseFilters filters, ProductQueryBuilder query) {
        if (filters.getMinPrice() != null || filters.getMaxPrice() != null) {
            query.whereArrayElementRange(
                    "offers", "price.price", filters.getMinPrice(), filters.getMaxPrice());
        }
    }
}
