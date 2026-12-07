package use_case.sign_up;

/** Receives the result of signing up. */
public interface SignupOutputBoundary {
  /** Shows that the account was created. */
  void prepareSuccessView(SignupOutputData outputData);

  /** Shows why the account could not be created. */
  void prepareFailView(String errorMessage);
}
