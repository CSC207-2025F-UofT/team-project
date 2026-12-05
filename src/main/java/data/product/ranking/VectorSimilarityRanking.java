package data.product.ranking;

import data.embedding.Embedder;
import data.product.ProductQueryBuilder;
import uses.browse.BrowseFilters;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;

/**
 * Strategy: orders products by how close one of their stored vectors is to the embedding of
 * part of the user's filters. One class covers every vector search; each kind is a factory
 * method that says what to embed, with which {@link Embedder}, and which field to compare:
 * <ul>
 *   <li>{@link #bySearchText}: semantic search on the text embedding.</li>
 *   <li>{@link #byColors}: color matching on the Oklab histogram.</li>
 * </ul>
 * A new kind of vector search, such as by image, is a new factory method plus a line in
 * {@code AppBuilder}.
 *
 * @param <I> the embedder's input type
 * @param <V> the embedder's vector type
 */
public final class VectorSimilarityRanking<I, V> implements ProductRanking {
    /** The document field holding each product's text embedding. */
    public static final String TEXT_FIELD = "embedding";
    /** The document field holding each product's Oklab color histogram. */
    public static final String COLOR_FIELD = "oklab";

    /** Adds a nearest-vector ordering to a query; needed because each vector type has its own overload. */
    @FunctionalInterface
    interface NearestSearch<V> {
        ProductQueryBuilder nearest(ProductQueryBuilder query, int count, V vector);
    }

    private final Embedder<I, V> embedder;
    private final Function<BrowseFilters, Optional<I>> input;
    private final String field;
    private final int maxResults;
    private final NearestSearch<V> nearestSearch;

    private VectorSimilarityRanking(Embedder<I, V> embedder,
                                    Function<BrowseFilters, Optional<I>> input, String field,
                                    int maxResults, NearestSearch<V> nearestSearch) {
        if (maxResults <= 0) {
            throw new IllegalArgumentException("maxResults must be positive");
        }
        this.embedder = embedder;
        this.input = input;
        this.field = field;
        this.maxResults = maxResults;
        this.nearestSearch = nearestSearch;
    }

    /**
     * Semantic search: ranks by similarity to the search text, so "warm winter coat" also
     * finds "insulated parka". Applies when the user typed a search.
     * @param embedder turns text into a text embedding
     * @param maxResults the most products a search returns; vector searches need a limit
     * @return the ranking
     */
    public static VectorSimilarityRanking<String, float[]> bySearchText(
            Embedder<String, float[]> embedder, int maxResults) {
        return new VectorSimilarityRanking<>(embedder,
                filters -> filters.hasSearchText()
                        ? Optional.of(filters.getSearchText()) : Optional.empty(),
                TEXT_FIELD, maxResults, ProductQueryBuilder::nearest);
    }

    /**
     * Color matching: ranks by similarity to the chosen colors. Applies when the user
     * picked at least one color.
     * @param embedder turns hex colors into an Oklab histogram
     * @param maxResults the most products a search returns; vector searches need a limit
     * @return the ranking
     */
    public static VectorSimilarityRanking<Collection<String>, double[]> byColors(
            Embedder<Collection<String>, double[]> embedder, int maxResults) {
        return new VectorSimilarityRanking<>(embedder,
                filters -> filters.hasColors()
                        ? Optional.<Collection<String>>of(filters.getColors())
                        : Optional.empty(),
                COLOR_FIELD, maxResults, ProductQueryBuilder::nearest);
    }

    @Override
    public boolean appliesTo(BrowseFilters filters) {
        return input.apply(filters).isPresent();
    }

    @Override
    public void apply(BrowseFilters filters, ProductQueryBuilder query) {
        I value = input.apply(filters).orElseThrow(
                () -> new IllegalStateException("Ranking does not apply to these filters"));
        nearestSearch.nearest(query, maxResults, embedder.embed(value)).embeddingField(field);
    }
}
