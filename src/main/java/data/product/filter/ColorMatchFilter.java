package data.product.filter;

import data.embedding.Embedder;
import data.product.ProductQueryBuilder;
import data.product.ranking.VectorSimilarityRanking;
import uses.browse.BrowseFilters;

import java.util.Collection;

/**
 * Strategy: keeps only products whose colors are close enough to the user's chosen colors.
 *
 * <p>This works alongside a ranking: when the user also types a search, results are ordered
 * by text similarity and this filter drops products in the wrong colors. It assumes the
 * {@code oklab} field uses cosine similarity, where 1 means the same colors and 0 means none
 * in common.
 *
 * <p>It only filters when there is search text. Without it, the color ranking already orders
 * results by color similarity, and a {@code VectorDistance} condition in {@code WHERE} cannot
 * use the vector index: Cosmos would compute it for every product, which makes color-only
 * searches slow.
 */
public final class ColorMatchFilter implements ProductFilter {
    /**
     * A reasonable starting threshold. Raise it for stricter color matches, lower it if color
     * searches return too few products.
     */
    public static final double DEFAULT_MIN_SIMILARITY = 0.3;

    private final Embedder<Collection<String>, double[]> embedder;
    private final double minSimilarity;

    /**
     * @param embedder turns the chosen colors into a histogram
     * @param minSimilarity the lowest color similarity a product may have
     */
    public ColorMatchFilter(Embedder<Collection<String>, double[]> embedder,
                            double minSimilarity) {
        if (!Double.isFinite(minSimilarity)) {
            throw new IllegalArgumentException("minSimilarity must be finite");
        }
        this.embedder = embedder;
        this.minSimilarity = minSimilarity;
    }

    @Override
    public void apply(BrowseFilters filters, ProductQueryBuilder query) {
        if (filters.hasColors() && filters.hasSearchText()) {
            query.whereVectorSimilarityAtLeast(VectorSimilarityRanking.COLOR_FIELD,
                    embedder.embed(filters.getColors()), minSimilarity);
        }
    }
}
