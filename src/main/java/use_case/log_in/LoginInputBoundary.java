package use_case.log_in;

import use_case.log_in.LoginInputData;

/** Entry point of the Log In use case. */
public interface LoginInputBoundary {
  /** Checks the username and password; the result goes to the output boundary. */
  void execute(LoginInputData inputData);
}
