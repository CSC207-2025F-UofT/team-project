package use_case.log_in;

/** The username and password the user typed to log in. */
public class LoginInputData {
  private final String username;

  private final String password;

  /** Creates the input for logging in. */
  public LoginInputData(String username, String password) {
    this.username = username;
    this.password = password;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }
}
