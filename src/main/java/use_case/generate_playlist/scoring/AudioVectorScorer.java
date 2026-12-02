package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;
import java.util.List;

/**
 * Leaf scorer in the Composite pattern that evaluates sonic similarity between a
 * candidate track's 9-D normalized audio vector and the user's closest K-Means
 * taste centroid using centered Cosine Similarity.
 */
public class AudioVectorScorer implements SimilarityScorer {

    private static final String[] TRAIT_NAMES = {
            "acousticness", "danceability", "energy", "instrumentalness",
            "liveness", "loudness", "speechiness", "tempo", "mood/valence"
    };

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
            final double sim = centeredCosineSimilarity(candidateVec, centroid);
            if (sim > bestScore) {
                bestScore = sim;
                bestCentroid = centroid;
            }
        }

        final String explanation = buildExplanation(candidateVec, bestCentroid);
        return ScoreResult.of(bestScore, explanation);
    }

    /**
     * Computes centered cosine similarity mapped cleanly to [0.0, 1.0].
     *
     * @param a first normalized vector in [0, 1]^n
     * @param b second normalized vector in [0, 1]^n
     * @return similarity score in [0.0, 1.0]
     */
    public static double centeredCosineSimilarity(double[] a, double[] b) {
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            final double ca = a[i] - 0.5;
            final double cb = b[i] - 0.5;
            dot += ca * cb;
            normA += ca * ca;
            normB += cb * cb;
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.5;
        }
        final double cosine = dot / (Math.sqrt(normA) * Math.sqrt(normB));
        return (cosine + 1.0) / 2.0;
    }

    private String buildExplanation(double[] candidateVec, double[] centroid) {
        int topIndex = 0;
        double smallestDiff = Double.MAX_VALUE;
        for (int i = 0; i < candidateVec.length; i++) {
            final double diff = Math.abs(candidateVec[i] - centroid[i]);
            if (diff < smallestDiff) {
                smallestDiff = diff;
                topIndex = i;
            }
        }
        return "Sonic match (" + TRAIT_NAMES[topIndex] + ")";
    }
}