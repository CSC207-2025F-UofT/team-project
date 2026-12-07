package use_case.login;

/**
 * Stores authenticated user information.
 */

public class LoginOutputData {
  private final String userId;
  private final String username;
  private final String name;
  private final String zipCode;
  private final String countryCode;

  /**
   * Constructs the login output data.
   *
   * @param userId the unique user identifier
   * @param username the authenticated username
   * @param name the user's name
   * @param zipCode the user's postal code
   * @param countryCode the user's country code
   */
  public LoginOutputData(
          String userId,
          String username,
          String name,
          String zipCode,
          String countryCode) {
    this.userId = userId;
    this.username = username;
    this.name = name;
    this.zipCode = zipCode;
    this.countryCode = countryCode;
  }

  public String getUserId() {
    return userId;
  }

  public String getUsername() {
    return username;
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
