package use_case.generate_playlist.scoring;

import entity.AudioFeatures;
import entity.Song;

/**
 * Component interface for the Composite design pattern.
 * Evaluates how closely a candidate {@link Song} matches a user's {@link TasteProfile}.
 */
public interface SimilarityScorer {

    /**
     * Computes a similarity score in [0.0, 1.0] for the given candidate song.
     *
     * @param candidate         the candidate song to evaluate
     * @param candidateFeatures optional audio features for the candidate (may be null)
     * @param tasteProfile      the user's extracted taste profile
     * @return a {@link ScoreResult} indicating score, availability, and explanation
     */
    ScoreResult score(Song candidate,
                      AudioFeatures candidateFeatures,
                      TasteProfile tasteProfile);
}