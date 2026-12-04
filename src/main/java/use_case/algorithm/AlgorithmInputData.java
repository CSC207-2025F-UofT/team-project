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
    private boolean isRandomMode;
    private String username;
    private String style;
    private String topColor;
    private String bottomColor;
    private String layeringPreference;
    private String zipCode;
    private String countryCode;

    /**
     * Constructs input data for generating an outfit.
     */

    //if the user doesn't provide preferences
    public AlgorithmInputData() {
        this(false, null, null, null, null, "Either", null, null);
    }

    //if the user does provide preferences
    public AlgorithmInputData(boolean isRandomMode,
                              String username,
                              String style,
                              String topColor,
                              String bottomColor,
                              String layeringPreference,
                              String zipCode,
                              String countryCode) {
        this.isRandomMode = isRandomMode;
        this.username = this.username;
        this.style = style;
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.layeringPreference = layeringPreference;
        this.zipCode = zipCode;
        this.countryCode = countryCode;
    }

    //constructor for testing (if the program cannot retrieve zipCode/countryCode)
    public AlgorithmInputData(boolean isRandomMode,
                              String username,
                              String style,
                              String topColor,
                              String bottomColor,
                              String layeringPreference) {
        this(isRandomMode,null, style, topColor, bottomColor, layeringPreference, null, null);
    }

    /**
     * Updates the user's personalized outfit preferences in one call.
     *
     * @param topColor           preferred color for the top item
     * @param bottomColor        preferred color for the bottom item
     * @param style              selected style vibe
     * @param layeringPreference layering preference ("yes", "no", or "either")
     */
    public void setPreferences(String topColor,
                               String bottomColor,
                               String style,
                               String layeringPreference) {
        this.isRandomMode = false;
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.style = style;
        this.layeringPreference = layeringPreference;
    }

    /**
     * Updates whether random outfit selection mode is enabled.
     *
     * @param randomMode {@code true} to enable random mode, {@code false} for personalized mode
     */
    public void setRandomMode(boolean randomMode) {
        this.isRandomMode = randomMode;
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
     * Returns the User's username.
     *
     * @return {@code username} if the User has it available, {@code null} otherwise
     */
    public String getUsername() {  return username; }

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
     * Returns the user's zip code.
     *
     * @return the zip code string
     */
    public String getZipCode() { return zipCode;}

    /**
     * Returns the user's country code.
     *
     * @return the country code string
     */
    public String getCountryCode() { return countryCode; }

}