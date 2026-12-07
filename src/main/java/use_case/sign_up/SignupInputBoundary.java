package use_case.sign_up;

/** Entry point of the Sign Up use case. */
public interface SignupInputBoundary {
  /** Creates the account if the input is valid; the result goes to the output boundary. */
  void execute(SignupInputData inputData);
}