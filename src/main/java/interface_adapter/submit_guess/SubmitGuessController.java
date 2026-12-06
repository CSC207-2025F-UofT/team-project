package interface_adapter.submit_guess;

import use_case.submit_guess.SubmitGuessInputBoundary;
import use_case.submit_guess.SubmitGuessInputData;

/**
 * Controller for the submit guess use case
 */
public class SubmitGuessController {
  private final SubmitGuessInputBoundary inputBoundary;

  public SubmitGuessController(SubmitGuessInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(String guess) {
    final SubmitGuessInputData inputData = new SubmitGuessInputData(guess);
    inputBoundary.execute(inputData);
  }
}
