package use_case.log_in;

/** Receives the result of logging in. */
public interface LoginOutputBoundary {
  /** Shows that the user is logged in. */
  void prepareSuccessView(LoginOutputData outputData);

  /** Shows why the user could not log in. */
  void prepareFailView(String errorMessage);
}
