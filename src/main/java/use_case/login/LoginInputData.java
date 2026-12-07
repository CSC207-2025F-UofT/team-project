package use_case.login;

/** The Input Data for the Login Use Case. */
public class LoginInputData {

  private final String username;
  private final String password;

  /** Creates the input data for this use case. */
  public LoginInputData(String username, String password) {
    this.username = username;
    this.password = password;
  }

  String getUsername() {
    return username;
  }

  String getPassword() {
    return password;
  }
}
