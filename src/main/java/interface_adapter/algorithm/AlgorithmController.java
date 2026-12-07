package interface_adapter.algorithm;

import use_case.algorithm.AlgorithmInputBoundary;
import use_case.algorithm.AlgorithmInputData;

/**
 * Controller for the outfit recommendation algorithm use case. Translates UI
 * actions into {@link AlgorithmInputData} and invokes
 * {@link AlgorithmInputBoundary}.
 */
public class AlgorithmController {

  /** Use case input boundary invoked to generate outfits. */
  private final AlgorithmInputBoundary algorithmInteractor;

  /**
   * Constructs an {@code AlgorithmController} with its use case interactor.
   *
   * @param interactor the algorithm use case input boundary
   */
  public AlgorithmController(final AlgorithmInputBoundary interactor) {
    this.algorithmInteractor = interactor;
  }

  /**
   * Triggers outfit generation in random mode, ignoring style, color, and
   * layering filters.
   */
  public void generateRandom() {
    final AlgorithmInputData inputData = new AlgorithmInputData(
        true,
        null,
        null,
        null,
        null,
        "Either",
        null,
        null
    );
    algorithmInteractor.execute(inputData);
  }

  /**
   * Triggers personalized outfit generation with the user's selected
   * preferences.
   *
   * @param topColor           chosen top color
   * @param bottomColor        chosen bottom color
   * @param style              chosen style
   * @param layeringPreference chosen layering preference ("yes", "no", or
   *                           "either")
   */
  public void execute(final String topColor,
                      final String bottomColor,
                      final String style,
                      final String layeringPreference) {
    final AlgorithmInputData inputData = new AlgorithmInputData(
        false,
        null,
        null,
        null,
        null,
        "Either",
        null,
        null
    );
    inputData.setPreferences(topColor, bottomColor, style, layeringPreference);
    algorithmInteractor.execute(inputData);
  }

  /**
   * Overload allowing zip and country code to be passed explicitly when
   * available.
   *
   * @param isRandomMode       whether random mode is active
   * @param username           username whose closet is queried, or {@code null}
   * @param topColor           chosen top color
   * @param bottomColor        chosen bottom color
   * @param style              chosen style
   * @param layeringPreference chosen layering preference
   * @param zipCode            location zip code, or {@code null}
   * @param countryCode        location country code, or {@code null}
   */
  public void execute(final boolean isRandomMode,
                      final String username,
                      final String topColor,
                      final String bottomColor,
                      final String style,
                      final String layeringPreference,
                      final String zipCode,
                      final String countryCode) {
    final AlgorithmInputData inputData = new AlgorithmInputData(
        isRandomMode,
        username,
        style,
        topColor,
        bottomColor,
        layeringPreference,
        zipCode,
        countryCode
    );
    algorithmInteractor.execute(inputData);
  }
}
