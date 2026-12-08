package use_case.generate_playlist.scoring;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pure Java K-Means clusterer for grouping a user's liked songs into distinct
 * sonic taste pockets (e.g., energetic electronic vs. acoustic indie).
 */
public class KMeansClusterer {

    private static final int MAX_ITERATIONS = 50;

    /**
     * Clusters the given feature vectors into up to {@code numClusters} centroids.
     *
     * @param vectors     list of equal-length normalized audio feature vectors
     * @param numClusters target number of clusters (must be at least 1)
     * @return list of cluster centroid vectors
     */
    public List<double[]> cluster(List<double[]> vectors, int numClusters) {
        if (vectors == null || vectors.isEmpty()) {
            return Collections.emptyList();
        }
        final int effectiveK = Math.max(1, Math.min(numClusters, vectors.size()));
        final int dims = vectors.get(0).length;

        if (effectiveK == vectors.size()) {
            final List<double[]> direct = new ArrayList<>();
            for (double[] vec : vectors) {
                direct.add(vec.clone());
            }
            return direct;
        }

        final List<double[]> centroids = initializeCentroids(vectors, effectiveK);
        final int[] assignments = new int[vectors.size()];
        Arrays.fill(assignments, -1);

        for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
            boolean changed = false;
            for (int i = 0; i < vectors.size(); i++) {
                final int nearest = findNearestCentroid(vectors.get(i), centroids);
                if (assignments[i] != nearest) {
                    assignments[i] = nearest;
                    changed = true;
                }
            }
            if (!changed) {
                break;
            }
            recomputeCentroids(vectors, assignments, centroids, dims);
        }

        return centroids;
    }

    /**
     * Deterministic farthest-point seeding: selects the first vector, then iteratively
     * picks the point farthest from its nearest existing centroid.
     */
    private List<double[]> initializeCentroids(List<double[]> vectors, int k) {
        final List<double[]> centroids = new ArrayList<>();
        centroids.add(vectors.get(0).clone());

        while (centroids.size() < k) {
            int bestIndex = 0;
            double maxMinDist = -1.0;

            for (int i = 0; i < vectors.size(); i++) {
                double minDist = Double.MAX_VALUE;
                for (double[] centroid : centroids) {
                    final double dist = squaredDistance(vectors.get(i), centroid);
                    if (dist < minDist) {
                        minDist = dist;
                    }
                }
                if (minDist > maxMinDist) {
                    maxMinDist = minDist;
                    bestIndex = i;
                }
            }
            centroids.add(vectors.get(bestIndex).clone());
        }
        return centroids;
    }

    private int findNearestCentroid(double[] vector, List<double[]> centroids) {
        int bestIdx = 0;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < centroids.size(); i++) {
            final double dist = squaredDistance(vector, centroids.get(i));
            if (dist < bestDist) {
                bestDist = dist;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private void recomputeCentroids(List<double[]> vectors,
                                    int[] assignments,
                                    List<double[]> centroids,
                                    int dims) {
        final int k = centroids.size();
        final double[][] sums = new double[k][dims];
        final int[] counts = new int[k];

        for (int i = 0; i < vectors.size(); i++) {
            final int cluster = assignments[i];
            counts[cluster]++;
            for (int d = 0; d < dims; d++) {
                sums[cluster][d] += vectors.get(i)[d];
            }
        }

        for (int c = 0; c < k; c++) {
            if (counts[c] > 0) {
                final double[] updated = new double[dims];
                for (int d = 0; d < dims; d++) {
                    updated[d] = sums[c][d] / counts[c];
                }
                centroids.set(c, updated);
            }
        }
    }

    private double squaredDistance(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            final double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return sum;
    }
}