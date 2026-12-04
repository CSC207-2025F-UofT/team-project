package data.product.filter;

import data.product.ProductQueryBuilder;
import com.azure.cosmos.models.SqlQuerySpec;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductFilterTest {
    private static SqlQuerySpec query(ProductFilter filter, BrowseFilters filters) {
        ProductQueryBuilder builder = new ProductQueryBuilder().first();
        filter.apply(filters, builder);
        return builder.build();
    }

    @Test
    void categoryFilterMatchesTitleText() {
        SqlQuerySpec query = query(new CategoryFilter(), new BrowseFilters("Hats", "", null, null));

        assertEquals("SELECT * FROM c WHERE CONTAINS(c.category.title, @p0, true)",
                query.getQueryText());
        assertEquals("Hats", query.getParameters().get(0).getValue(String.class));
    }

    @Test
    void genderFilterMatchesExactly() {
        SqlQuerySpec query = query(new GenderFilter(), new BrowseFilters("", "male", null, null));

        assertEquals("SELECT * FROM c WHERE c.gender = @p0", query.getQueryText());
        assertEquals("male", query.getParameters().get(0).getValue(String.class));
    }

    @Test
    void priceRangeFilterAllowsOpenUpperEnd() {
        SqlQuerySpec query = query(new PriceRangeFilter(), new BrowseFilters("", "", 10.0, null));

        assertEquals("SELECT * FROM c WHERE EXISTS (SELECT VALUE o FROM o IN c.offers"
                + " WHERE o.price.price >= @p0)", query.getQueryText());
    }

    @Test
    void unsetFiltersAddNothing() {
        for (ProductFilter filter : new ProductFilter[] {
                new CategoryFilter(), new GenderFilter(), new PriceRangeFilter()}) {
            assertEquals("SELECT * FROM c", query(filter, BrowseFilters.none()).getQueryText());
        }
    }
}
