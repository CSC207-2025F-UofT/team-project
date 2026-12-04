package data.product.filter;

import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

/** Strategy: keeps products whose category title contains the chosen text, ignoring case. */
public final class CategoryFilter implements ProductFilter {
    @Override
    public void apply(BrowseFilters filters, ProductQueryBuilder query) {
        if (!filters.getCategory().isEmpty()) {
            query.whereContainsText("category.title", filters.getCategory());
        }
    }
}
