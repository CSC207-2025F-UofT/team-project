package use_case.algorithm;

import entity.ClothingItem;
import entity.Outfit;
import java.util.List;

/**
 * {@link OutfitSelectionMethod} implementation that selects an outfit tailored
 * to the user's preferences from valid candidate outfits.
 */


public class PersonalizedMethod implements OutfitSelectionMethod{
    /**
     * Selects an outfit matching the user's preferences from the provided candidates.
     *
     * @param candidates eligible {@link Outfit} combinations
     * @param inputData  the {@link AlgorithmInputData} containing user style and layering preferences
     * @return a selected {@link Outfit}, or {@code null} if {@code candidates} is empty
     */
    @Override
    public Outfit selectOutfit(List<Outfit> candidates, AlgorithmInputData inputData) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        if (inputData == null) {
            return candidates.get(0);
        }

        String targetTopColor = normalizeColor(inputData.getTopColor());
        String targetBottomColor = normalizeColor(inputData.getBottomColor());

        Outfit bestMatch = candidates.get(0);
        int bestScore = computeScore(bestMatch, targetTopColor, targetBottomColor);

        for (int i = 1; i < candidates.size(); i++) {
            Outfit current = candidates.get(i);
            int score = computeScore(current, targetTopColor, targetBottomColor);
            if (score > bestScore) {
                bestScore = score;
                bestMatch = current;
            }
        }

        return bestMatch;
    }

    /**
     * Scores a candidate {@link Outfit} based on how well its items match the user's
     * preferred top and bottom colors.
     *
     * @param outfit              the candidate {@link Outfit} being evaluated
     * @param targetTopColor      normalized preferred top color, or {@code null} if unspecified
     * @param targetBottomColor   normalized preferred bottom color, or {@code null} if unspecified
     * @return total color-match score for the outfit (higher means more matches)
     */
    private int computeScore(Outfit outfit, String targetTopColor, String targetBottomColor) {
        int score = 0;

        if (targetTopColor != null) {
            if (outfit.getTop() != null && targetTopColor.equalsIgnoreCase(outfit.getTop().getColor())) {
                score += 2;
            }
            for (ClothingItem layer : outfit.getLayers()) {
                if (targetTopColor.equalsIgnoreCase(layer.getColor())) {
                    score += 1;
                }
            }
        }

        if (targetBottomColor != null && outfit.getBottom() != null
                && targetBottomColor.equalsIgnoreCase(outfit.getBottom().getColor())) {
            score += 2;
        }

        return score;
    }

    /**
     * Normalizes a color preference string by trimming whitespace and treating
     * {@code null}, blank, or {@code "Any"} values as {@code null} (no preference).
     *
     * @param color raw color preference string from input data
     * @return trimmed color name, or {@code null} if no specific color was requested
     */
    private String normalizeColor(String color) {
        if (color == null || color.isBlank() || "Any".equalsIgnoreCase(color.trim())) {
            return null;
        }
        return color.trim();
    }
}
