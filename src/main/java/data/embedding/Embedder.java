package data.embedding;

/**
 * Turns an input into a vector that can be compared with stored product vectors by
 * similarity. Every embedder in the app shares this interface, so rankings, filters and
 * decorators such as {@link CachingEmbedder} work with any of them:
 * <ul>
 *   <li>{@link TextEmbeder}: search text to an Azure Foundry text embedding
 *       ({@code float[]}).</li>
 *   <li>{@link OklabEmbeder}: hex colors to an Oklab color histogram ({@code double[]}).</li>
 * </ul>
 *
 * @param <I> the input type, such as the search text or the chosen colors
 * @param <V> the vector type, such as {@code float[]} or {@code double[]}
 */
public interface Embedder<I, V> {
    /**
     * Embeds the input. Callers must not modify the returned vector.
     * @param input the value to embed
     * @return the embedding vector
     * @throws IllegalArgumentException if the input is empty or malformed
     * @throws IllegalStateException if an embedding service cannot be reached
     */
    V embed(I input);
}
