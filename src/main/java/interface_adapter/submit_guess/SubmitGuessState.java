package interface_adapter.submit_guess;

import entity.GuessResult;

import java.util.ArrayList;
import java.util.List;

/**
 * State for the Submit Guess View model
 */
public class SubmitGuessState {
  private final List<GuessResult> previouslyGuessed = new ArrayList<>();
  private int guessesRemaining;
  private String failure;
  private int zoomStep;
  private String username;

  public void setPreviouslyGuessed(List<GuessResult> guesses) {
    List<GuessResult> copy = new ArrayList<>(guesses);
    this.previouslyGuessed.clear();
    this.previouslyGuessed.addAll(copy);
  }

  public void initialize(List<GuessResult> guesses, int guessesRemaining, int zoomStep) {
    setPreviouslyGuessed(guesses);
    this.guessesRemaining = guessesRemaining;
    this.zoomStep = zoomStep;
    this.failure = null;
  }

  public void reset() {
    previouslyGuessed.clear();
    guessesRemaining = 0;
    zoomStep = 0;
    failure = null;
  }

  public void setGuessesRemaining(int remaining) {
    this.guessesRemaining = remaining;
  }

  public void setFailure(String message) {
    this.failure = message;
  }

  public void setZoomStep(int zoomStep) {
    this.zoomStep = zoomStep;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public List<GuessResult> getPreviouslyGuessed() {
    return previouslyGuessed;
  }

  public int getGuessesRemaining() {
    return guessesRemaining;
  }

  public String getFailure() {
    return failure;
  }

  public int getZoomStep() {
    return zoomStep;
  }

  public String getUsername() {
    return username;
  }

}