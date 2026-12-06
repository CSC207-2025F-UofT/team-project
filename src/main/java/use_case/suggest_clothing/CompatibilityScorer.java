package use_case.suggest_clothing;

import entity.ClothingItem;

import java.util.List;
import java.util.Map;

/**
 * Port to whatever judges how well clothes go together: a local model now,
 * the Wear House web API later. It only scores; sorting is the use case's job.
 */
public interface CompatibilityScorer {
    /**
     * @param outfitSoFar items already picked (never empty)
     * @param candidates  items to score (never empty)
     * @return a score for every candidate id; higher means a better match
     * @throws RuntimeException if scoring is unavailable (e.g. the API cannot be reached)
     */
    Map<String, Double> score(List<ClothingItem> outfitSoFar, List<ClothingItem> candidates);
}
