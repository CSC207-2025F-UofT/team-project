package use_case.submit_guess;

import java.util.LinkedHashSet;

public class SubmitGuessOutputData {

  private final LinkedHashSet<String> previouslyGuessed;
  private final boolean correctGuess;
  private final int guessesRemaining;
  private final int zoomStep;
  private final String imageURL;
  private final String correctCityName;
  private final boolean roundOver;

  public SubmitGuessOutputData(boolean correctGuess, LinkedHashSet<String> previouslyGuessed,
                               int guessesRemaining, int zoomStep, String imageURL,
                               String correctCityName, boolean roundOver) {
    this.previouslyGuessed = previouslyGuessed;
    this.correctGuess = correctGuess;
    this.guessesRemaining = guessesRemaining;
    this.zoomStep = zoomStep;
    this.imageURL = imageURL;
    this.correctCityName = correctCityName;
    this.roundOver = roundOver;
  }

  public boolean isCorrectGuess() {
    return correctGuess;
  }

  public LinkedHashSet<String> getPreviouslyGuessed() {
    return this.previouslyGuessed;
  }

  public int getGuessesRemaining() { return this.guessesRemaining; }

  public int getZoomStep() { return this.zoomStep; }

  public String getImageURL() { return this.imageURL; }

  public String getCorrectCityName() { return this.correctCityName; }

  public boolean isRoundOver() { return this.roundOver; }
}
