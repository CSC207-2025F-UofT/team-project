package use_case.submit_guess;

/**
 * Input boundary for the submit guess use case
 */
public interface SubmitGuessInputBoundary {
  /**
   * executes the submit guess use case
   * @param inputData input data
   */
  void execute(SubmitGuessInputData inputData);
}
