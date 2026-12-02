package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;

/**
 * Leaf scorer in the Composite pattern that scores how close a candidate's
 * release year is to the user's average listening era using exponential decay.
 */
public class EraProximityScorer implements SimilarityScorer {

    private static final double DECAY_YEARS = 15.0;

    @Override
    public ScoreResult score(Song candidate,
                             AudioFeatures candidateFeatures,
                             TasteProfile tasteProfile) {
        if (candidate == null
                || candidate.getReleaseYear() <= 0
                || tasteProfile == null
                || tasteProfile.getAverageReleaseYear() <= 0.0) {
            return ScoreResult.unavailable();
        }

        final double yearDiff = Math.abs(
                candidate.getReleaseYear() - tasteProfile.getAverageReleaseYear());
        final double score = Math.exp(-yearDiff / DECAY_YEARS);
        final String explanation = "Era: " + candidate.getReleaseYear();
        return ScoreResult.of(score, explanation);
    }
}