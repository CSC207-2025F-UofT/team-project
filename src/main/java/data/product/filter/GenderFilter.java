package data.product.filter;

import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

/** Strategy: keeps products for the chosen gender. */
public final class GenderFilter implements ProductFilter {
    @Override
    public void apply(BrowseFilters filters, ProductQueryBuilder query) {
        if (!filters.getGender().isEmpty()) {
            query.whereEquals("gender", filters.getGender());
        }
    }
}
