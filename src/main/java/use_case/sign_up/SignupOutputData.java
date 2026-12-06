package use_case.sign_up;

/** The result of a successful sign up. */
public class SignupOutputData {
  private final String username;

  /** Creates the result for the new account. */
  public SignupOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
