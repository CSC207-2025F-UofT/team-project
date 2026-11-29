package interface_adapter.submit_guess;

import entity.Round;
import use_case.submit_guess.SubmitGuessInputBoundary;
import use_case.submit_guess.SubmitGuessInputData;

public class SubmitGuessController {
  private final SubmitGuessInputBoundary inputBoundary;

  public SubmitGuessController(SubmitGuessInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(String guess, Round round) {
    final SubmitGuessInputData inputData = new SubmitGuessInputData(guess, round);
    inputBoundary.execute(inputData);
  }
}
