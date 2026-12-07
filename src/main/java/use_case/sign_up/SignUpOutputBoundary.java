package use_case.sign_up;

/**
 * Defines the output boundary for user registration results.
 */
public interface SignUpOutputBoundary {
  void prepareSuccessView(SignUpOutputData outputData);

  void prepareFailView(String errorMessage);
}
