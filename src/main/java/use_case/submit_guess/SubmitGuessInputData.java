package use_case.submit_guess;

public class SubmitGuessInputData {

  private final String guess;

  public SubmitGuessInputData(String guess) {
    this.guess = guess;
  }

  public String getGuess() {
    return guess;
  }
}
