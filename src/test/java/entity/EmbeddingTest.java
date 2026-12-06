package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmbeddingTest {
    @Test
    void isStoredAtUnitLength() {
        Embedding e = new Embedding(new float[] {
            3f, 4f
        });
        assertArrayEquals(new float[] {
            0.6f, 0.8f
        }, e.toArray(), 1e-6f);
    }

    @Test
    void cosineSimilarityOfKnownVectors() {
        Embedding x = new Embedding(new float[] {
            1f, 0f
        });
        assertEquals(1.0, x.cosineSimilarity(new Embedding(new float[] {
            5f, 0f
        })), 1e-6);
        assertEquals(0.0, x.cosineSimilarity(new Embedding(new float[] {
            0f, 2f
        })), 1e-6);
        assertEquals(-1.0, x.cosineSimilarity(new Embedding(new float[] {
            -1f, 0f
        })), 1e-6);
    }

    @Test
    void cannotBeChangedFromOutside() {
        float[] raw = {1f, 0f};
        Embedding e = new Embedding(raw);
        raw[0] = 0f;
        e.toArray()[0] = 0f;
        assertEquals(1f, e.toArray()[0]);
    }

    @Test
    void rejectsInvalidVectors() {
        assertThrows(IllegalArgumentException.class, () -> new Embedding(new float[0]));
        assertThrows(IllegalArgumentException.class, () -> new Embedding(new float[] {
            0f, 0f
        }));
        assertThrows(IllegalArgumentException.class, () -> new Embedding(new float[] {
            Float.NaN
        }));
    }

    @Test
    void rejectsDifferentDimensions() {
        Embedding two = new Embedding(new float[] {
            1f, 0f
        });
        Embedding three = new Embedding(new float[] {
            1f, 0f, 0f
        });
        assertThrows(IllegalArgumentException.class, () -> two.cosineSimilarity(three));
    }
}
