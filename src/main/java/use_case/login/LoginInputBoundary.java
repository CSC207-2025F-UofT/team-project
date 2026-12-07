package use_case.login;

/**
 * Defines the input boundary for user authentication.
 */
public interface LoginInputBoundary {
  void execute(LoginInputData inputData);
}
