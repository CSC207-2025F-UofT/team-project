package use_case.algorithm;
import entity.WeatherData;
/**
 * Input data transfer object carrying user preferences and mode flags
 * from the controller into {@link AlgorithmInteractor}.
 */

/**
 * TODO: SOFIAA
 */
public class AlgorithmInputData {
    private final boolean isRandomMode;
    private final String style;
    private final String topColor;
    private final String bottomColor;
    private final String layeringPreference;
    private final WeatherData weatherCondition;

    /**
     * Constructs input data for generating an outfit.
     *
     * @param isRandomMode       {@code true} if generating a random outfit ignoring vibe/color preferences
     * @param style              selected style (e.g., Streetwear, Vintage, Minimalist)
     * @param topColor           preferred color for the top
     * @param bottomColor        preferred color for the bottom
     * @param layeringPreference layering preference (e.g., "Yes", "No", "Either")
     */
    public AlgorithmInputData(boolean isRandomMode,
                              String style,
                              String topColor,
                              String bottomColor,
                              String occasion,
                              String layeringPreference, WeatherData weatherCondition) {
        this.isRandomMode = isRandomMode;
        this.weatherCondition = weatherCondition;
        this.style = style;
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.layeringPreference = layeringPreference;
    }

    /**
     * Returns whether random outfit mode is enabled.
     *
     * @return {@code true} if random mode is active, {@code false} otherwise
     */
    public boolean isRandomMode() {
        return isRandomMode;
    }

    /**
     * Returns the selected style vibe.
     *
     * @return the vibe string
     */
    public String getStyle() {
        return style;
    }

    /**
     * Returns the requested color for the top item.
     *
     * @return the top color string
     */
    public String getTopColor() {
        return topColor;
    }

    /**
     * Returns the requested color for the bottom item.
     *
     * @return the bottom color string
     */
    public String getBottomColor() {
        return bottomColor;
    }

    /**
     * Returns the user's layering preference.
     *
     * @return the layering preference string
     */

    public String getLayeringPreference() {
        return layeringPreference;
    }

    /**
     * Returns the weather conditions.
     *
     * @return the layering preference string
     */
    public WeatherData getWeatherCondition() {return weatherCondition; }

}