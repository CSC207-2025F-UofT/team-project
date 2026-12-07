package data.product.filter;

import com.azure.cosmos.models.SqlQuerySpec;
import data.product.ProductQueryBuilder;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductFilterTest {
    private static final List<String> NO_COLORS = Collections.emptyList();

    private static SqlQuerySpec query(ProductFilter filter, BrowseFilters filters) {
        ProductQueryBuilder builder = new ProductQueryBuilder().first();
        filter.apply(filters, builder);
        return builder.build();
    }

    @Test
    void genderFilterMatchesExactly() {
        SqlQuerySpec query = query(new GenderFilter(),
                new BrowseFilters("", NO_COLORS, "male", null, null));

        assertEquals("SELECT * FROM c WHERE c.gender = @p0", query.getQueryText());
        assertEquals("male", query.getParameters().get(0).getValue(String.class));
    }

    @Test
    void priceRangeFilterAllowsOpenUpperEnd() {
        SqlQuerySpec query = query(new PriceRangeFilter(),
                new BrowseFilters("", NO_COLORS, "", 10.0, null));

        assertEquals("SELECT * FROM c WHERE EXISTS (SELECT VALUE o FROM o IN c.offers"
                + " WHERE o.price.price >= @p0)", query.getQueryText());
    }

    @Test
    void colorMatchFilterKeepsProductsAboveTheSimilarityThresholdWhenSearchingText() {
        List<String> embedded = new ArrayList<>();
        ColorMatchFilter filter = new ColorMatchFilter(hexCodes -> {
            embedded.addAll(hexCodes);
            return new double[] {0.25, 0.75};
        }, 0.4);

        SqlQuerySpec query = query(filter,
                new BrowseFilters("red dress", List.of("#ff0000", "#0000ff"), "", null, null));

        assertEquals("SELECT * FROM c WHERE VectorDistance(c.oklab, @p0) >= @p1",
                query.getQueryText());
        assertArrayEquals(new double[] {0.25, 0.75},
                query.getParameters().get(0).getValue(double[].class));
        assertEquals(0.4, query.getParameters().get(1).getValue(Double.class));
        assertEquals(List.of("#ff0000", "#0000ff"), embedded);
    }

    @Test
    void colorOnlySearchLeavesOrderingToTheColorRankingWithoutScanningEveryProduct() {
        ColorMatchFilter filter = new ColorMatchFilter(hexCodes -> {
            throw new AssertionError("colors should not be embedded by the filter");
        }, 0.3);

        SqlQuerySpec query = query(filter,
                new BrowseFilters("", List.of("#ff0000"), "", null, null));

        assertEquals("SELECT * FROM c", query.getQueryText());
    }

    @Test
    void unsetFiltersAddNothingAndNeverEmbed() {
        ColorMatchFilter colorFilter = new ColorMatchFilter(hexCodes -> {
            throw new AssertionError("colors should not be embedded");
        }, 0.3);
        for (ProductFilter filter : new ProductFilter[] {
                colorFilter, new GenderFilter(), new PriceRangeFilter()}) {
            assertEquals("SELECT * FROM c", query(filter, BrowseFilters.none()).getQueryText());
        }
    }
}
