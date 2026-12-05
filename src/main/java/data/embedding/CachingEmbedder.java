package data.embedding;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Decorator: wraps any {@link Embedder} and remembers its most recent results, so embedding
 * the same input again skips the slow or costly call. For example, retrying a search or
 * searching "red dress" twice calls Azure Foundry only once.
 *
 * <p>When the cache is full, the least recently used entry is dropped. Failures are not
 * cached, so a later call tries the inner embedder again. Inputs are used as map keys, so
 * they must be values that are not modified after the call, such as strings or
 * unmodifiable lists. Safe to use from several threads.
 *
 * @param <I> the input type
 * @param <V> the vector type
 */
public final class CachingEmbedder<I, V> implements Embedder<I, V> {
    private final Embedder<I, V> inner;
    private final UnaryOperator<V> copier;
    private final Map<I, V> cache;

    /**
     * @param inner the embedder whose results are cached
     * @param capacity the most results kept; must be positive
     * @param copier makes a copy of a vector, such as {@code float[]::clone}, so that callers
     *               never share an array with the cache
     */
    public CachingEmbedder(Embedder<I, V> inner, int capacity, UnaryOperator<V> copier) {
        if (inner == null || copier == null) {
            throw new IllegalArgumentException("Embedder and copier must not be null");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.inner = inner;
        this.copier = copier;
        this.cache = new LinkedHashMap<I, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<I, V> eldest) {
                return size() > capacity;
            }
        };
    }

    @Override
    public V embed(I input) {
        if (input == null) {
            return inner.embed(null);
        }
        synchronized (cache) {
            V cached = cache.get(input);
            if (cached != null) {
                return copier.apply(cached);
            }
        }
        // Not locked while embedding, so a slow network call does not block other threads.
        V vector = inner.embed(input);
        synchronized (cache) {
            cache.put(input, copier.apply(vector));
        }
        return vector;
    }
}
