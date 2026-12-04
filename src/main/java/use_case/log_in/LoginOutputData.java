package use_case.log_in;

/** The result of a successful log in. */
public class LoginOutputData {
  private final String username;

  /** Creates the result for the user who logged in. */
  public LoginOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
