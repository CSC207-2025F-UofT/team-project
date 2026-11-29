package use_case.submit_guess;

import entity.Round;

public class SubmitGuessInputData {

  private final String guess;
  private final Round round;

  public SubmitGuessInputData(String guess, Round round) {
    this.guess = guess;
    this.round = round;
  }

  public String getGuess() {
    return guess;
  }

  public Round getRound() {
    return round;
  }
}
