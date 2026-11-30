package interface_adapter.submit_guess;

import entity.City;
import entity.Round;

import java.util.LinkedHashSet;

public class SubmitGuessState {
  private final LinkedHashSet<String> previouslyGuessed = new LinkedHashSet<>();
  private int guessesRemaining;
  private String failure;
  private int zoomStep;
  private String username;
  private Round round;

  public void setPreviouslyGuessed(LinkedHashSet<String> guesses) {
    LinkedHashSet<String> copy = new LinkedHashSet<>(guesses);
    this.previouslyGuessed.clear();
    this.previouslyGuessed.addAll(copy);
  }

  public void reset() {
    previouslyGuessed.clear();
    guessesRemaining = 0;
    zoomStep = 0;
    failure = null;
    round = null;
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

  public void setRound(Round round) {
    this.round = round;
    if (round == null) {
      return;
    }
    this.guessesRemaining = round.attemptsRemaining();
    this.zoomStep = round.getZoomStep();
    this.failure = null;

    LinkedHashSet<String> names = new LinkedHashSet<>();
    for (City city : round.getGuesses()) {
      names.add(city.getName());
    }
    this.previouslyGuessed.clear();
    this.previouslyGuessed.addAll(names);
  }

  public LinkedHashSet<String> getPreviouslyGuessed() {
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

  public Round getRound() {
    return round;
  }
}