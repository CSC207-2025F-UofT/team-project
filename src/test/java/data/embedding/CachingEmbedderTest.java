package data.embedding;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CachingEmbedderTest {
    /** A fake embedder that counts calls and returns the input's length as its vector. */
    private static final class CountingEmbedder implements Embedder<String, float[]> {
        private final List<String> calls = new ArrayList<>();
        private RuntimeException failure;

        @Override
        public float[] embed(String input) {
            calls.add(input);
            if (failure != null) {
                throw failure;
            }
            return new float[] {input == null ? -1 : input.length()};
        }
    }

    private static CachingEmbedder<String, float[]> cache(CountingEmbedder inner, int capacity) {
        return new CachingEmbedder<>(inner, capacity, float[]::clone);
    }

    @Test
    void repeatedInputIsEmbeddedOnlyOnce() {
        CountingEmbedder inner = new CountingEmbedder();
        CachingEmbedder<String, float[]> embedder = cache(inner, 10);

        float[] first = embedder.embed("red dress");
        float[] second = embedder.embed("red dress");

        assertArrayEquals(first, second);
        assertEquals(List.of("red dress"), inner.calls);
    }

    @Test
    void differentInputsAreEachEmbedded() {
        CountingEmbedder inner = new CountingEmbedder();
        CachingEmbedder<String, float[]> embedder = cache(inner, 10);

        assertArrayEquals(new float[] {3f}, embedder.embed("hat"));
        assertArrayEquals(new float[] {5f}, embedder.embed("boots"));
        assertEquals(List.of("hat", "boots"), inner.calls);
    }

    @Test
    void leastRecentlyUsedEntryIsDroppedWhenFull() {
        CountingEmbedder inner = new CountingEmbedder();
        CachingEmbedder<String, float[]> embedder = cache(inner, 2);

        embedder.embed("a");
        embedder.embed("b");
        embedder.embed("a"); // "a" is now the most recently used
        embedder.embed("c"); // drops "b"
        embedder.embed("a");
        embedder.embed("b");

        assertEquals(List.of("a", "b", "c", "b"), inner.calls);
    }

    @Test
    void failuresAreNotCached() {
        CountingEmbedder inner = new CountingEmbedder();
        inner.failure = new IllegalStateException("service down");
        CachingEmbedder<String, float[]> embedder = cache(inner, 10);

        assertThrows(IllegalStateException.class, () -> embedder.embed("coat"));
        inner.failure = null;

        assertArrayEquals(new float[] {4f}, embedder.embed("coat"));
        assertEquals(2, inner.calls.size());
    }

    @Test
    void changingAReturnedVectorDoesNotChangeTheCache() {
        CachingEmbedder<String, float[]> embedder = cache(new CountingEmbedder(), 10);

        embedder.embed("scarf")[0] = 99f;
        embedder.embed("scarf")[0] = 42f;

        assertArrayEquals(new float[] {5f}, embedder.embed("scarf"));
    }

    @Test
    void nullInputIsPassedThroughWithoutCaching() {
        CountingEmbedder inner = new CountingEmbedder();
        CachingEmbedder<String, float[]> embedder = cache(inner, 10);

        embedder.embed(null);
        embedder.embed(null);

        assertEquals(2, inner.calls.size());
    }

    @Test
    void wrapsAnyEmbedderSuchAsTheOklabColorEmbedder() {
        List<Collection<String>> calls = new ArrayList<>();
        OklabEmbeder oklab = new OklabEmbeder();
        Embedder<Collection<String>, double[]> counting = hexCodes -> {
            calls.add(hexCodes);
            return oklab.embed(hexCodes);
        };
        CachingEmbedder<Collection<String>, double[]> embedder =
                new CachingEmbedder<>(counting, 10, double[]::clone);

        double[] first = embedder.embed(List.of("#ff0000", "#0000ff"));
        double[] second = embedder.embed(List.of("#ff0000", "#0000ff"));

        assertEquals(OklabEmbeder.HISTOGRAM_SIZE, first.length);
        assertArrayEquals(first, second);
        assertEquals(1, calls.size());
    }

    @Test
    void invalidArgumentsAreRejected() {
        CountingEmbedder inner = new CountingEmbedder();
        assertThrows(IllegalArgumentException.class, () -> cache(inner, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CachingEmbedder<>(null, 10, float[]::clone));
        assertThrows(IllegalArgumentException.class,
                () -> new CachingEmbedder<String, float[]>(inner, 10, null));
    }
}
