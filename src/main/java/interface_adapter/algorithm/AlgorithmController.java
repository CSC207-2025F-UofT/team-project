package interface_adapter.algorithm;

import entity.user.UserSession;
import use_case.algorithm.AlgorithmInputBoundary;
import use_case.algorithm.AlgorithmInputData;

/**
 * Controller for the outfit recommendation algorithm use case.
 * Translates UI actions into {@link AlgorithmInputData} and invokes {@link AlgorithmInputBoundary}.
 */
public class AlgorithmController {
    private final AlgorithmInputBoundary algorithmInteractor;
    private final UserSession userSession;

    public AlgorithmController(AlgorithmInputBoundary algorithmInteractor) {
        this(algorithmInteractor, null);
    }

    public AlgorithmController(AlgorithmInputBoundary algorithmInteractor,
                               UserSession userSession) {
        this.algorithmInteractor = algorithmInteractor;
        this.userSession = userSession;
    }

    private String resolveUsername() {
        if (userSession != null && userSession.isLoggedIn()
                && userSession.getCurrentUsername() != null
                && !userSession.getCurrentUsername().isBlank()) {
            return userSession.getCurrentUsername().trim();
        }
        return null;
    }

    /**
     * Triggers outfit generation in random mode, ignoring style/color/layering filters.
     */
    public void generateRandom() {
        AlgorithmInputData inputData = new AlgorithmInputData(
                true,
                resolveUsername(),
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
                resolveUsername(),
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
        String effectiveUsername = (username != null && !username.isBlank())
                ? username.trim()
                : resolveUsername();
        AlgorithmInputData inputData = new AlgorithmInputData(
                isRandomMode,
                effectiveUsername,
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
