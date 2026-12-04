package data.product;

import data.product.filter.CategoryFilter;
import data.product.filter.GenderFilter;
import data.product.filter.PriceRangeFilter;
import data.product.filter.ProductFilter;
import com.azure.cosmos.models.SqlQuerySpec;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CosmosDataBaseQueryTest {
    private static final List<ProductFilter> ALL_FILTERS =
            List.of(new CategoryFilter(), new GenderFilter(), new PriceRangeFilter());

    @Test
    void noFiltersSelectsEverything() {
        assertEquals("SELECT * FROM c",
                CosmosDataBase.buildQuery(BrowseFilters.none(), ALL_FILTERS).getQueryText());
    }

    @Test
    void filtersBecomeParameterizedConditions() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                new BrowseFilters(" Hoodies ", "female", 10.0, 50.0), ALL_FILTERS);

        assertEquals("SELECT * FROM c WHERE CONTAINS(c.category.title, @p0, true)"
                + " AND c.gender = @p1 AND EXISTS (SELECT VALUE o FROM o IN c.offers"
                + " WHERE o.price.price >= @p2 AND o.price.price <= @p3)", query.getQueryText());
        assertEquals("Hoodies", query.getParameters().get(0).getValue(String.class));
        assertEquals(4, query.getParameters().size());
    }

    @Test
    void everyGivenFilterIsApplied() {
        List<BrowseFilters> seen = new ArrayList<>();
        ProductFilter recording = (filters, query) -> seen.add(filters);
        BrowseFilters filters = new BrowseFilters("Hats", "", null, null);

        CosmosDataBase.buildQuery(filters, List.of(recording, recording));

        assertEquals(List.of(filters, filters), seen);
    }

    @Test
    void newFilterNeedsNoChangeToCosmosDataBase() {
        ProductFilter inStockOnly = (filters, query) -> query.whereEquals("inStock", true);

        assertEquals("SELECT * FROM c WHERE c.inStock = @p0",
                CosmosDataBase.buildQuery(BrowseFilters.none(), List.of(inStockOnly))
                        .getQueryText());
    }
}
