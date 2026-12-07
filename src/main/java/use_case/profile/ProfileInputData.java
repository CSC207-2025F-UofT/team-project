package use_case.profile;

/**
 * Stores the information submitted for a profile update.
 */
public class ProfileInputData {

  private final String name;
  private final String zipCode;
  private final String countryCode;

  /**
   * Constructs the profile input data.
   *
   * @param name the user's updated name
   * @param zipCode the user's updated postal code
   * @param countryCode the user's updated country code
   */
  public ProfileInputData(
          String name,
          String zipCode,
          String countryCode) {
    this.name = name;
    this.zipCode = zipCode;
    this.countryCode = countryCode;
  }

  public String getName() {
    return name;
  }

  public String getZipCode() {
    return zipCode;
  }

  public String getCountryCode() {
    return countryCode;
  }
}
