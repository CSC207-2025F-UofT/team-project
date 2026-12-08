package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;
import java.util.ArrayList;
import java.util.List;

/**
 * Composite node in the Composite design pattern.
 * Combines multiple weighted {@link SimilarityScorer} children, redistributes
 * weights when a child lacks data, and applies a confidence factor for partial coverage.
 */
public class CompositeSimilarityScorer implements SimilarityScorer {

    private static final double MIN_CONFIDENCE = 0.65;

    private final List<WeightedScorer> children = new ArrayList<>();

    /**
     * Adds a child scorer with a positive weight.
     *
     * @param scorer the child scorer (leaf or nested composite)
     * @param weight relative weight (must be greater than 0)
     * @throws IllegalArgumentException if scorer is null or weight is non-positive
     */
    public void addScorer(SimilarityScorer scorer, double weight) {
        if (scorer == null) {
            throw new IllegalArgumentException("Scorer cannot be null");
        }
        if (weight <= 0.0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        children.add(new WeightedScorer(scorer, weight));
    }

    @Override
    public ScoreResult score(Song candidate,
                             AudioFeatures candidateFeatures,
                             TasteProfile tasteProfile) {
        double weightedSum = 0.0;
        double activeWeightTotal = 0.0;
        double totalConfiguredWeight = 0.0;
        final List<String> explanations = new ArrayList<>();

        for (WeightedScorer child : children) {
            totalConfiguredWeight += child.weight;
            final ScoreResult result =
                    child.scorer.score(candidate, candidateFeatures, tasteProfile);
            if (result.isAvailable()) {
                weightedSum += result.getScore() * child.weight;
                activeWeightTotal += child.weight;
                if (!result.getExplanation().isEmpty()) {
                    explanations.add(result.getExplanation());
                }
            }
        }

        if (activeWeightTotal == 0.0) {
            return ScoreResult.unavailable();
        }

        final double normalizedScore = weightedSum / activeWeightTotal;
        final double coverage = activeWeightTotal / totalConfiguredWeight;
        final double confidence = MIN_CONFIDENCE + (1.0 - MIN_CONFIDENCE) * coverage;

        return ScoreResult.of(normalizedScore * confidence, String.join(" | ", explanations));
    }

    private static final class WeightedScorer {
        private final SimilarityScorer scorer;
        private final double weight;

        private WeightedScorer(SimilarityScorer scorer, double weight) {
            this.scorer = scorer;
            this.weight = weight;
        }
    }
}