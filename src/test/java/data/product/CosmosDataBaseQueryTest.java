package data.product;

import com.azure.cosmos.models.SqlQuerySpec;
import data.product.filter.ColorMatchFilter;
import data.product.filter.GenderFilter;
import data.product.filter.PriceRangeFilter;
import data.product.filter.ProductFilter;
import data.product.ranking.ProductRanking;
import data.product.ranking.VectorSimilarityRanking;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CosmosDataBaseQueryTest {
    private static final List<ProductFilter> ALL_FILTERS = List.of(
            new ColorMatchFilter(hexCodes -> new double[] {1.0, 0.0}, 0.3),
            new GenderFilter(), new PriceRangeFilter());
    private static final List<ProductRanking> ALL_RANKINGS = List.of(
            VectorSimilarityRanking.bySearchText(text -> new float[] {0.5f, 0.5f}, 100),
            VectorSimilarityRanking.byColors(hexCodes -> new double[] {1.0, 0.0}, 100));
    private static final String FIELDS = "c.id, c.title, c.description, c.brands, c.images,"
            + " c.category, c.gender, c.age, c.materials, c.key_features, c.colors, c.offers,"
            + " c.variants, c.structured_attributes, c.ratings";

    private static BrowseFilters filters(String searchText, List<String> colors) {
        return new BrowseFilters(searchText, colors, "", null, null);
    }

    @Test
    void noFiltersSelectsEverything() {
        assertEquals("SELECT " + FIELDS + " FROM c", CosmosDataBase.buildQuery(
                BrowseFilters.none(), ALL_FILTERS, ALL_RANKINGS).getQueryText());
    }

    @Test
    void filtersBecomeParameterizedConditions() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                new BrowseFilters("", Collections.emptyList(), "female", 10.0, 50.0),
                ALL_FILTERS, ALL_RANKINGS);

        assertEquals("SELECT " + FIELDS + " FROM c WHERE c.gender = @p0 AND EXISTS (SELECT VALUE o FROM o IN"
                + " c.offers WHERE o.price.price >= @p1 AND o.price.price <= @p2)",
                query.getQueryText());
        assertEquals("female", query.getParameters().get(0).getValue(String.class));
        assertEquals(3, query.getParameters().size());
    }

    @Test
    void searchTextRanksByTextEmbedding() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                filters("red dress", Collections.emptyList()), ALL_FILTERS, ALL_RANKINGS);

        assertEquals("SELECT TOP 100 " + FIELDS + " FROM c ORDER BY VectorDistance(c.embedding, @embedding)",
                query.getQueryText());
    }

    @Test
    void colorsAloneRankByOklabAndKeepOnlyCloseColors() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                filters("", List.of("#ff0000")), ALL_FILTERS, ALL_RANKINGS);

        assertEquals("SELECT TOP 100 " + FIELDS + " FROM c WHERE VectorDistance(c.oklab, @p0) >= @p1"
                + " ORDER BY VectorDistance(c.oklab, @embedding)", query.getQueryText());
    }

    @Test
    void searchTextAndColorsRankByTextAndFilterByColor() {
        SqlQuerySpec query = CosmosDataBase.buildQuery(
                filters("red dress", List.of("#ff0000")), ALL_FILTERS, ALL_RANKINGS);

        assertEquals("SELECT TOP 100 " + FIELDS + " FROM c WHERE VectorDistance(c.oklab, @p0) >= @p1"
                + " ORDER BY VectorDistance(c.embedding, @embedding)", query.getQueryText());
        assertEquals(0.3, query.getParameters().get(1).getValue(Double.class));
    }

    @Test
    void onlyTheFirstApplicableRankingIsUsed() {
        List<String> applied = new ArrayList<>();
        ProductRanking never = recordingRanking("never", false, applied);
        ProductRanking first = recordingRanking("first", true, applied);
        ProductRanking second = recordingRanking("second", true, applied);

        CosmosDataBase.buildQuery(BrowseFilters.none(), List.of(),
                List.of(never, first, second));

        assertEquals(List.of("first"), applied);
    }

    @Test
    void everyGivenFilterIsApplied() {
        List<BrowseFilters> seen = new ArrayList<>();
        ProductFilter recording = (filters, query) -> seen.add(filters);
        BrowseFilters filters = filters("hats", List.of());

        CosmosDataBase.buildQuery(filters, List.of(recording, recording), List.of());

        assertEquals(List.of(filters, filters), seen);
    }

    @Test
    void vectorSearchNeverReturnsTheVectors() {
        String query = CosmosDataBase.buildQuery(filters("nike", List.of("#ff0000")),
                ALL_FILTERS, ALL_RANKINGS).getQueryText();
        String selected = query.substring("SELECT ".length(), query.indexOf(" FROM c"));

        assertFalse(selected.contains("*"));
        assertFalse(selected.contains("embedding"));
        assertFalse(selected.contains("oklab"));
    }

    @Test
    void newFilterNeedsNoChangeToCosmosDataBase() {
        ProductFilter inStockOnly = (filters, query) -> query.whereEquals("inStock", true);

        assertEquals("SELECT " + FIELDS + " FROM c WHERE c.inStock = @p0",
                CosmosDataBase.buildQuery(BrowseFilters.none(), List.of(inStockOnly), List.of())
                        .getQueryText());
    }

    private static ProductRanking recordingRanking(
            String name, boolean applies, List<String> applied) {
        return new ProductRanking() {
            @Override
            public boolean appliesTo(BrowseFilters filters) {
                return applies;
            }

            @Override
            public void apply(BrowseFilters filters, ProductQueryBuilder query) {
                applied.add(name);
            }
        };
    }
}
