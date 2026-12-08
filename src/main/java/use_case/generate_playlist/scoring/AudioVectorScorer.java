package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;
import java.util.List;

/**
 * Leaf scorer in the Composite pattern that evaluates sonic similarity between a
 * candidate track's 9-D normalized audio vector and the user's closest K-Means
 * taste centroid using weighted Euclidean distance.
 */
public class AudioVectorScorer implements SimilarityScorer {

    private static final String[] TRAIT_NAMES = {
            "acousticness", "danceability", "energy", "instrumentalness",
            "liveness", "loudness", "speechiness", "tempo", "mood/valence"
    };

    private static final double[] FEATURE_WEIGHTS = {
            1.5, // acousticness
            1.8, // danceability
            2.0, // energy
            1.0, // instrumentalness
            0.3, // liveness
            0.8, // loudness
            0.3, // speechiness
            1.5, // tempo
            1.8  // valence
    };

    private static final double DISTANCE_DECAY = 2.5;

    @Override
    public ScoreResult score(Song candidate,
                             AudioFeatures candidateFeatures,
                             TasteProfile tasteProfile) {
        if (candidateFeatures == null
                || tasteProfile == null
                || tasteProfile.getAudioCentroids().isEmpty()) {
            return ScoreResult.unavailable();
        }

        final double[] candidateVec = candidateFeatures.toNormalizedVector();
        final List<double[]> centroids = tasteProfile.getAudioCentroids();

        double bestScore = -1.0;
        double[] bestCentroid = centroids.get(0);

        for (double[] centroid : centroids) {
            final double sim = vectorSimilarity(candidateVec, centroid);
            if (sim > bestScore) {
                bestScore = sim;
                bestCentroid = centroid;
            }
        }

        final String explanation = buildExplanation(candidateVec, bestCentroid);
        return ScoreResult.of(bestScore, explanation);
    }

    /**
     * Computes weighted Euclidean similarity mapped cleanly to (0.0, 1.0].
     *
     * @param a first normalized vector in [0, 1]^n
     * @param b second normalized vector in [0, 1]^n
     * @return similarity score in [0.0, 1.0]
     */
    public static double vectorSimilarity(double[] a, double[] b) {
        double weightedSqSum = 0.0;
        double totalWeight = 0.0;

        for (int i = 0; i < a.length && i < b.length; i++) {
            final double weight = i < FEATURE_WEIGHTS.length ? FEATURE_WEIGHTS[i] : 1.0;
            final double diff = a[i] - b[i];
            weightedSqSum += weight * diff * diff;
            totalWeight += weight;
        }

        if (totalWeight == 0.0) {
            return 0.5;
        }
        final double rmsDistance = Math.sqrt(weightedSqSum / totalWeight);
        return Math.exp(-rmsDistance * DISTANCE_DECAY);
    }

    private String buildExplanation(double[] candidateVec, double[] centroid) {
        int topIndex = 0;
        double smallestDiff = Double.MAX_VALUE;
        for (int i = 0; i < candidateVec.length; i++) {
            if (i < FEATURE_WEIGHTS.length && FEATURE_WEIGHTS[i] < 1.0) {
                continue;
            }
            final double diff = Math.abs(candidateVec[i] - centroid[i]);
            if (diff < smallestDiff) {
                smallestDiff = diff;
                topIndex = i;
            }
        }
        return "Sonic match (" + TRAIT_NAMES[topIndex] + ")";
    }
}