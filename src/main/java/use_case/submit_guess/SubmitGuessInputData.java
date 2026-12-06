package use_case.submit_guess;

/**
 * input data for the submit guess use case
 */
public class SubmitGuessInputData {

  private final String guess;

  public SubmitGuessInputData(String guess) {
    this.guess = guess;
  }

  public String getGuess() {
    return guess;
  }
}
