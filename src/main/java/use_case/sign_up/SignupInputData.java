package use_case.sign_up;

/** The username and password the user chose. */
public class SignupInputData {
  private final String username;

  private final String password;

  /** Creates the input for signing up. */
  public SignupInputData(String username, String password) {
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
