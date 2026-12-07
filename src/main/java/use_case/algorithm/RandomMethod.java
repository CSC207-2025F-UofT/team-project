package use_case.algorithm;

import entity.Outfit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * {@link OutfitSelectionMethod} implementation that selects an outfit randomly
 * from valid candidate outfits without prioritizing style, color or layering
 * preferences.
 */
public class RandomMethod implements OutfitSelectionMethod {

  /**
   * Randomly selects an outfit from the provided candidates.
   *
   * @param candidates eligible {@link Outfit} combinations
   * @param inputData  the {@link AlgorithmInputData} (vibe/color preferences
   *                   are ignored)
   * @return a randomly chosen {@link Outfit}, or {@code null} if
   *         {@code candidates} is empty
   */
  @Override
  public Outfit selectOutfit(final List<Outfit> candidates,
                             final AlgorithmInputData inputData) {
    if (candidates == null || candidates.isEmpty()) {
      return null;
    }
    final int randomIndex = ThreadLocalRandom.current().nextInt(
        candidates.size());
    return candidates.get(randomIndex);
  }
}
