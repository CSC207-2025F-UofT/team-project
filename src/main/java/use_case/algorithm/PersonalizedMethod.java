package use_case.algorithm;

import entity.ClothingItem;
import entity.Outfit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * {@link OutfitSelectionMethod} implementation that selects an outfit tailored
 * to the user's preferences from valid candidate outfits.
 */
public class PersonalizedMethod implements OutfitSelectionMethod {

  /** Score bonus when top or bottom matches requested color. */
  private static final int PRIMARY_COLOR_SCORE = 2;

  /** Score bonus when a layer item matches requested top color. */
  private static final int LAYER_COLOR_SCORE = 1;

  /** Random source used to break ties among top-scoring outfits. */
  private final Random random;

  /**
   * Creates a {@code PersonalizedMethod} with a default {@link Random}
   * instance.
   */
  public PersonalizedMethod() {
    this(new Random());
  }

  /**
   * Creates a {@code PersonalizedMethod} using the provided {@link Random}
   * source (intended for deterministic tests).
   *
   * @param randomSource random generator for tie-breaking
   */
  PersonalizedMethod(final Random randomSource) {
    this.random = (randomSource != null) ? randomSource : new Random();
  }

  /**
   * Selects an outfit matching the user's preferences from the provided
   * candidates.
   *
   * @param candidates eligible {@link Outfit} combinations
   * @param inputData  the {@link AlgorithmInputData} containing user style and
   *                   layering preferences
   * @return a selected {@link Outfit}, or {@code null} if {@code candidates}
   *         is empty
   */
  @Override
  public Outfit selectOutfit(final List<Outfit> candidates,
                             final AlgorithmInputData inputData) {
    if (candidates == null || candidates.isEmpty()) {
      return null;
    }
    if (inputData == null) {
      return candidates.get(0);
    }

    final String targetTopColor = normalizeColor(inputData.getTopColor());
    final String targetBottomColor = normalizeColor(inputData.getBottomColor());

    int bestScore = Integer.MIN_VALUE;
    final List<Outfit> bestMatches = new ArrayList<>();

    for (Outfit candidate : candidates) {
      final int score = computeScore(
          candidate, targetTopColor, targetBottomColor);
      if (score > bestScore) {
        bestScore = score;
        bestMatches.clear();
        bestMatches.add(candidate);
      } else if (score == bestScore) {
        bestMatches.add(candidate);
      }
    }

    return bestMatches.get(random.nextInt(bestMatches.size()));
  }

  /**
   * Scores a candidate {@link Outfit} based on how well its items match the
   * user's preferred top and bottom colors.
   *
   * @param outfit            the candidate {@link Outfit} being evaluated
   * @param targetTopColor    normalized preferred top color, or {@code null} if
   *                          unspecified
   * @param targetBottomColor normalized preferred bottom color, or {@code null}
   *                          if unspecified
   * @return total color-match score for the outfit (higher means more matches)
   */
  private int computeScore(final Outfit outfit,
                           final String targetTopColor,
                           final String targetBottomColor) {
    int score = 0;

    if (targetTopColor != null) {
      if (outfit.getTop() != null
          && targetTopColor.equalsIgnoreCase(outfit.getTop().getColor())) {
        score += PRIMARY_COLOR_SCORE;
      }
      if (outfit.getLayers() != null) {
        for (ClothingItem layer : outfit.getLayers()) {
          if (layer != null
              && targetTopColor.equalsIgnoreCase(layer.getColor())) {
            score += LAYER_COLOR_SCORE;
          }
        }
      }
    }

    if (targetBottomColor != null && outfit.getBottom() != null
        && targetBottomColor.equalsIgnoreCase(
        outfit.getBottom().getColor())) {
      score += PRIMARY_COLOR_SCORE;
    }

    return score;
  }

  /**
   * Normalizes a color preference string by trimming whitespace and treating
   * {@code null}, blank, or {@code "Any"} values as {@code null} (no
   * preference).
   *
   * @param color raw color preference string from input data
   * @return trimmed color name, or {@code null} if no specific color was
   *         requested
   */
  private String normalizeColor(final String color) {
    if (color == null || color.isBlank()
        || "Any".equalsIgnoreCase(color.trim())) {
      return null;
    }
    return color.trim();
  }
}
