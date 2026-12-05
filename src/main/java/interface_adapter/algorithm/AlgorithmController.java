package interface_adapter.algorithm;

import use_case.algorithm.AlgorithmInputBoundary;
import use_case.algorithm.AlgorithmInputData;

/**
 * Controller for the outfit recommendation algorithm use case.
 * Translates UI actions into {@link AlgorithmInputData} and invokes {@link AlgorithmInputBoundary}.
 */
public class AlgorithmController {
    private final AlgorithmInputBoundary algorithmInteractor;

    public AlgorithmController(AlgorithmInputBoundary algorithmInteractor) {
        this.algorithmInteractor = algorithmInteractor;
    }

    /**
     * Triggers outfit generation in random mode, ignoring style/color/layering filters.
     */
    public void generateRandom() {
        AlgorithmInputData inputData = new AlgorithmInputData(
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
     * Triggers personalized outfit generation with the user's selected preferences.
     *
     * @param topColor           chosen top color
     * @param bottomColor        chosen bottom color
     * @param style              chosen style
     * @param layeringPreference chosen layering preference ("yes", "no", or "either")
     */
    public void execute(String topColor,
                        String bottomColor,
                        String style,
                        String layeringPreference) {
        AlgorithmInputData inputData = new AlgorithmInputData(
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
     * Overload allowing zip and country code to be passed explicitly when available.
     */
    public void execute(boolean isRandomMode,
                        String username,
                        String topColor,
                        String bottomColor,
                        String style,
                        String layeringPreference,
                        String zipCode,
                        String countryCode) {
        AlgorithmInputData inputData = new AlgorithmInputData(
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
