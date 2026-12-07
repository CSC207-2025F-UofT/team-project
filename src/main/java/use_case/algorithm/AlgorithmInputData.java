package use_case.algorithm;

/**
 * Input data transfer object carrying user preferences and mode flags from the
 * controller into {@link AlgorithmInteractor}.
 */
public class AlgorithmInputData {

  /** Whether random outfit selection mode is enabled. */
  private boolean isRandomMode;

  /** Target username for closet lookup. */
  private final String username;

  /** Selected style vibe. */
  private String style;

  /** Preferred color for the top item. */
  private String topColor;

  /** Preferred color for the bottom item. */
  private String bottomColor;

  /** Layering preference ("yes", "no", or "either"). */
  private String layeringPreference;

  /** Optional location zip code override. */
  private final String zipCode;

  /** Optional location country code override. */
  private final String countryCode;

  /**
   * Constructs input data for tests when zip and country codes are omitted.
   *
   * @param randomMode      whether random mode is active
   * @param targetUsername  username whose closet is queried
   * @param targetStyle     selected style vibe
   * @param preferredTop    preferred color for the top item
   * @param preferredBottom preferred color for the bottom item
   * @param layeringPref    layering preference string
   */
  public AlgorithmInputData(final boolean randomMode,
                            final String targetUsername,
                            final String targetStyle,
                            final String preferredTop,
                            final String preferredBottom,
                            final String layeringPref) {
    this(randomMode, targetUsername, targetStyle, preferredTop,
        preferredBottom, layeringPref, null, null);
  }

  /**
   * Constructs input data with full mode, user, preference, and location
   * fields.
   *
   * @param randomMode      whether random mode is active
   * @param targetUsername  username whose closet is queried
   * @param targetStyle     selected style vibe
   * @param preferredTop    preferred color for the top item
   * @param preferredBottom preferred color for the bottom item
   * @param layeringPref    layering preference string
   * @param targetZipCode   location zip code, or {@code null}
   * @param targetCountry   location country code, or {@code null}
   */
  public AlgorithmInputData(final boolean randomMode,
                            final String targetUsername,
                            final String targetStyle,
                            final String preferredTop,
                            final String preferredBottom,
                            final String layeringPref,
                            final String targetZipCode,
                            final String targetCountry) {
    this.isRandomMode = randomMode;
    this.username = targetUsername;
    this.style = targetStyle;
    this.topColor = preferredTop;
    this.bottomColor = preferredBottom;
    this.layeringPreference = layeringPref;
    this.zipCode = targetZipCode;
    this.countryCode = targetCountry;
  }

  /**
   * Updates the user's personalized outfit preferences in one call.
   *
   * @param preferredTop    preferred color for the top item
   * @param preferredBottom preferred color for the bottom item
   * @param targetStyle     selected style vibe
   * @param layeringPref    layering preference ("yes", "no", or "either")
   */
  public void setPreferences(final String preferredTop,
                             final String preferredBottom,
                             final String targetStyle,
                             final String layeringPref) {
    this.isRandomMode = false;
    this.topColor = preferredTop;
    this.bottomColor = preferredBottom;
    this.style = targetStyle;
    this.layeringPreference = layeringPref;
  }

  /**
   * Updates whether random outfit selection mode is enabled.
   *
   * @param randomMode {@code true} to enable random mode, {@code false} for
   *                   personalized mode
   */
  public void setRandomMode(final boolean randomMode) {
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
   * @return {@code username} if the User has it available, {@code null}
   *         otherwise
   */
  public String getUsername() {
    return username;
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
   * Returns the user's zip code.
   *
   * @return the zip code string
   */
  public String getZipCode() {
    return zipCode;
  }

  /**
   * Returns the user's country code.
   *
   * @return the country code string
   */
  public String getCountryCode() {
    return countryCode;
  }
}
