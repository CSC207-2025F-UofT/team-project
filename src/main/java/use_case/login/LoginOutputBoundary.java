package use_case.login;

/**
 * Defines the output boundary for login results.
 */
public interface LoginOutputBoundary {
  void prepareSuccessView(LoginOutputData outputData);

  void prepareFailView(String error);
}
