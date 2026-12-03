package use_case.submit_guess;

import entity.Round;
import entity.GuessResult;

import java.util.List;

/**
 * output data for the submit guess use case
 */
public class SubmitGuessOutputData {

  private final List<GuessResult> previouslyGuessed;
  private final boolean correctGuess;
  private final int guessesRemaining;
  private final int zoomStep;
  private final String imageURL;
  private final String correctCityName;
  private final boolean roundOver;
  private final Round round;

  public SubmitGuessOutputData(boolean correctGuess, List<GuessResult> previouslyGuessed,
                               int guessesRemaining, int zoomStep, String imageURL,
                               String correctCityName, Round round) {
    this.previouslyGuessed = previouslyGuessed;
    this.correctGuess = correctGuess;
    this.guessesRemaining = guessesRemaining;
    this.zoomStep = zoomStep;
    this.imageURL = imageURL;
    this.correctCityName = correctCityName;
    this.round = round;
    this.roundOver = round.isOver();
  }

  public boolean isCorrectGuess() {
    return correctGuess;
  }

  public List<GuessResult> getPreviouslyGuessed() {
    return this.previouslyGuessed;
  }

  public int getGuessesRemaining() { return this.guessesRemaining; }

  public int getZoomStep() { return this.zoomStep; }

  public String getImageURL() { return this.imageURL; }

  public String getCorrectCityName() { return this.correctCityName; }

  public Round getRound(){return round;}

  public boolean isRoundOver() { return this.roundOver; }
}
