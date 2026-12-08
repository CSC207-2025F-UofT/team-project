package use_case.generate_playlist.scoring;

/**
 * Immutable result returned by a {@link SimilarityScorer}.
 * Tracks whether enough data existed to score the candidate so composite scorers
 * can gracefully redistribute weights when a signal is unavailable.
 */
public class ScoreResult {

    private final double score;
    private final boolean available;
    private final String explanation;

    private ScoreResult(double score, boolean available, String explanation) {
        this.score = Math.max(0.0, Math.min(1.0, score));
        this.available = available;
        this.explanation = explanation == null ? "" : explanation;
    }

    /**
     * Creates an available score result in [0.0, 1.0] with a short explanation.
     *
     * @param score       the normalized similarity score
     * @param explanation a human-readable summary of why this score was produced
     * @return an available ScoreResult
     */
    public static ScoreResult of(double score, String explanation) {
        return new ScoreResult(score, true, explanation);
    }

    /**
     * Creates a marker result indicating this scorer lacked data for the candidate.
     *
     * @return an unavailable ScoreResult
     */
    public static ScoreResult unavailable() {
        return new ScoreResult(0.0, false, "");
    }

    public double getScore() {
        return score;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getExplanation() {
        return explanation;
    }
}