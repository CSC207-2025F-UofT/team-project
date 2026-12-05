package entity;

import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable style vector of a clothing item (e.g. produced by FashionCLIP).
 * Stored at unit length, so cosine similarity is a plain dot product.
 */
public final class Embedding {
    private final float[] values;

    public Embedding(float[] raw) {
        Objects.requireNonNull(raw, "raw");
        if (raw.length == 0) {
            throw new IllegalArgumentException("An embedding needs at least one value.");
        }
        double sumOfSquares = 0;
        for (float v : raw) {
            if (!Float.isFinite(v)) {
                throw new IllegalArgumentException("An embedding cannot contain NaN or infinity.");
            }
            sumOfSquares += (double) v * v;
        }
        if (sumOfSquares == 0) {
            throw new IllegalArgumentException("An embedding cannot be all zeros.");
        }
        double length = Math.sqrt(sumOfSquares);
        this.values = new float[raw.length];
        for (int i = 0; i < raw.length; i++) {
            values[i] = (float) (raw[i] / length);
        }
    }

    public int dimension() {
        return values.length;
    }

    /** Defensive copy: callers can never change this embedding. */
    public float[] toArray() {
        return values.clone();
    }

    /** 1 = same direction (very similar), 0 = unrelated, -1 = opposite. */
    public double cosineSimilarity(Embedding other) {
        if (other.values.length != values.length) {
            throw new IllegalArgumentException("Embeddings have different dimensions: "
                    + values.length + " vs " + other.values.length + ".");
        }
        double dot = 0;
        for (int i = 0; i < values.length; i++) {
            dot += (double) values[i] * other.values[i];
        }
        return dot;
    }

    @Override public boolean equals(Object o) {
        return o instanceof Embedding && Arrays.equals(values, ((Embedding) o).values);
    }

    @Override public int hashCode() {
        return Arrays.hashCode(values);
    }
}
