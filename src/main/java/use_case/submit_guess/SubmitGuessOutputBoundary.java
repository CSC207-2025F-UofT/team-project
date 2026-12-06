package use_case.submit_guess;

/**
 * Output boundary for the submit guess use case
 */
public interface SubmitGuessOutputBoundary {
  /**
   * prepares the failure view for the submit guess use case
   * @param failure explanation of the failure
   */
  void prepareFailView(String failure);

  /**
   * prepares the success view for the submit guess use case
   * @param outputData the output data
   */
  void prepareSuccessView(SubmitGuessOutputData outputData);
}
