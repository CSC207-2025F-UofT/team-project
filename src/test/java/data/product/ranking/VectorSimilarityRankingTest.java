package data.product.ranking;

import com.azure.cosmos.models.SqlQuerySpec;
import data.product.ProductQueryBuilder;
import org.junit.jupiter.api.Test;
import uses.browse.BrowseFilters;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorSimilarityRankingTest {
    private static final BrowseFilters TEXT =
            new BrowseFilters("linen shirt", Collections.emptyList(), "", null, null);
    private static final BrowseFilters COLORS =
            new BrowseFilters("", List.of("#112233"), "", null, null);

    @Test
    void searchTextRankingAppliesOnlyWhenTheUserTypedASearch() {
        ProductRanking ranking =
                VectorSimilarityRanking.bySearchText(text -> new float[] {1f}, 50);

        assertTrue(ranking.appliesTo(TEXT));
        assertFalse(ranking.appliesTo(COLORS));
        assertFalse(ranking.appliesTo(BrowseFilters.none()));
    }

    @Test
    void searchTextRankingOrdersByTheTextEmbedding() {
        List<String> embedded = new ArrayList<>();
        ProductRanking ranking = VectorSimilarityRanking.bySearchText(text -> {
            embedded.add(text);
            return new float[] {0.1f, 0.2f};
        }, 50);
        ProductQueryBuilder builder = new ProductQueryBuilder();

        ranking.apply(TEXT, builder);
        SqlQuerySpec query = builder.build();

        assertEquals("SELECT TOP 50 * FROM c ORDER BY VectorDistance(c.embedding, @embedding)",
                query.getQueryText());
        assertArrayEquals(new float[] {0.1f, 0.2f},
                query.getParameters().get(0).getValue(float[].class));
        assertEquals(List.of("linen shirt"), embedded);
    }

    @Test
    void colorRankingAppliesOnlyWhenTheUserPickedColors() {
        ProductRanking ranking =
                VectorSimilarityRanking.byColors(hexCodes -> new double[] {1.0}, 50);

        assertTrue(ranking.appliesTo(COLORS));
        assertFalse(ranking.appliesTo(TEXT));
        assertFalse(ranking.appliesTo(BrowseFilters.none()));
    }

    @Test
    void colorRankingOrdersByTheOklabHistogramOfTheChosenColors() {
        List<Collection<String>> embedded = new ArrayList<>();
        ProductRanking ranking = VectorSimilarityRanking.byColors(hexCodes -> {
            embedded.add(hexCodes);
            return new double[] {0.5, 0.5};
        }, 75);
        ProductQueryBuilder builder = new ProductQueryBuilder();

        ranking.apply(COLORS, builder);
        SqlQuerySpec query = builder.build();

        assertEquals("SELECT TOP 75 * FROM c ORDER BY VectorDistance(c.oklab, @embedding)",
                query.getQueryText());
        assertArrayEquals(new double[] {0.5, 0.5},
                query.getParameters().get(0).getValue(double[].class));
        assertEquals(List.of(List.of("#112233")), embedded);
    }

    @Test
    void applyingARankingThatDoesNotApplyIsAnError() {
        ProductRanking ranking =
                VectorSimilarityRanking.bySearchText(text -> new float[] {1f}, 50);

        assertThrows(IllegalStateException.class,
                () -> ranking.apply(COLORS, new ProductQueryBuilder()));
    }

    @Test
    void embeddingFailurePropagatesSoTheInteractorCanReportIt() {
        ProductRanking ranking = VectorSimilarityRanking.bySearchText(text -> {
            throw new IllegalStateException("service down");
        }, 50);

        assertThrows(IllegalStateException.class,
                () -> ranking.apply(TEXT, new ProductQueryBuilder()));
    }

    @Test
    void resultLimitMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> VectorSimilarityRanking.bySearchText(text -> new float[] {1f}, 0));
        assertThrows(IllegalArgumentException.class,
                () -> VectorSimilarityRanking.byColors(hexCodes -> new double[] {1.0}, -1));
    }
}
