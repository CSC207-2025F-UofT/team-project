package data;

import com.azure.cosmos.models.SqlQuerySpec;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CosmosDataBaseQueryTest {
    @Test
    void noFiltersSelectsEverything() {
        assertEquals("SELECT * FROM c",
                CosmosDataBase.buildQuery(BrowseFilters.none()).getQueryText());
    }

    @Test
    void filtersBecomeParameterizedConditions() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                new BrowseFilters(" Hoodies ", "female", 10.0, 50.0));

        assertEquals("SELECT * FROM c WHERE CONTAINS(c.category.title, @p0, true)"
                + " AND c.gender = @p1 AND EXISTS (SELECT VALUE o FROM o IN c.offers"
                + " WHERE o.price.price >= @p2 AND o.price.price <= @p3)", query.getQueryText());
        assertEquals("Hoodies", query.getParameters().get(0).getValue(String.class));
        assertEquals(4, query.getParameters().size());
    }
}
