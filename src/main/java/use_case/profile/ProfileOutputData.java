package use_case.profile;

/**
 * Stores the user information returned by the profile use case.
 */
public class ProfileOutputData {
  private final String username;
  private final String name;
  private final String zipCode;
  private final String countryCode;

  /**
   * Constructs the profile output data.
   *
   * @param username the user's username
   * @param name the user's name
   * @param zipCode the user's postal code
   * @param countryCode the user's country code
   */
  public ProfileOutputData(
          String username,
          String name,
          String zipCode,
          String countryCode) {
    this.username = username;
    this.name = name;
    this.zipCode = zipCode;
    this.countryCode = countryCode;
  }

  public String getName() {
    return name;
  }

  public String getUsername() {
    return username;
  }

  public String getZipCode() {
    return zipCode;
  }

  public String getCountryCode() {
    return countryCode;
  }
}
