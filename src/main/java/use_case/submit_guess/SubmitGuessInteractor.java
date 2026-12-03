package use_case.submit_guess;

import entity.City;
import entity.GuessResult;
import entity.GuessResultDirection;
import entity.Round;
import use_case.MapImageProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactor for the Submit guess use case
 */
public class SubmitGuessInteractor implements SubmitGuessInputBoundary {
  private final SubmitGuessDataAccessInterface dataAccess;
  private final SubmitGuessOutputBoundary presenter;
  private final MapImageProvider imageProvider;
  private static final double EARTH_RADIUS = 6371; // in km

  public SubmitGuessInteractor(SubmitGuessDataAccessInterface dataAccess,
                               SubmitGuessOutputBoundary presenter,
                               MapImageProvider imageProvider) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
    this.imageProvider = imageProvider;
  }

  private int getDistanceToTarget(City guess, City target) {
    double targetLat = Math.toRadians(target.getLat());
    double guessLat = Math.toRadians(guess.getLat());

    double latDiff = targetLat - guessLat;
    double lonDiff = Math.toRadians(target.getLon()) - Math.toRadians(guess.getLon());

    // haversine formula
    double a = Math.pow(Math.sin(latDiff / 2), 2)
      + Math.cos(targetLat) * Math.cos(guessLat) * Math.pow(Math.sin(lonDiff / 2), 2);
    return Math.toIntExact(Math.round(2 * EARTH_RADIUS * Math.asin(Math.sqrt(a))));
  }

  private GuessResultDirection getDirectionToTarget(City guess, City target) {
    double latDiff = Math.toRadians(target.getLat()) - Math.toRadians(guess.getLat());
    double lonDiff = Math.toRadians(target.getLon()) - Math.toRadians(guess.getLon());

    lonDiff = ((lonDiff + Math.PI) % (2 * Math.PI) + 2 * Math.PI) % (2 * Math.PI) - Math.PI;

    if (Math.abs(latDiff) >= Math.abs(lonDiff)) {
      return latDiff > 0 ? GuessResultDirection.UP : GuessResultDirection.DOWN;
    }
    return lonDiff > 0 ? GuessResultDirection.RIGHT : GuessResultDirection.LEFT;
    }

  @Override
  public void execute(SubmitGuessInputData inputData) {
    Round round = dataAccess.getCurrentRound();

    if (round == null) {
      presenter.prepareFailView("No round in progress");
      return;
    }

    if (round.isOver()) {
      presenter.prepareFailView("Round over");
      return;
    }

    String guess = inputData.getGuess().trim().toLowerCase();
    if (guess.isEmpty()) {
      presenter.prepareFailView("Guess box empty");
      return;
    }

    City city = dataAccess.findCityByName(guess);
    if (city == null) {
      presenter.prepareFailView("No city found");
      return;
    }

    if (round.getGuesses().contains(city)) {
      presenter.prepareFailView("City already guessed");
      return;
    }

    round.addGuess(city);

    boolean win = city.equals(round.getTarget());
    if (win) {
      round.endRound(true);
    } else if (round.attemptsRemaining() <= 0) {
      round.endRound(false);
    }

    String imageURL = "";
    if (!round.isOver()) {
      imageURL = imageProvider.getImageURL(round.getTarget(), round.getZoomStep());
    }
    dataAccess.saveRound(round);

    List<GuessResult> guessResults = new ArrayList<>();
    City target = round.getTarget();
    for (City guessedCity : round.getGuesses()) {
      guessResults.add(new GuessResult(
        guessedCity.getName(),
        getDistanceToTarget(guessedCity, target),
        getDirectionToTarget(guessedCity, target)));
    }

    String correctCity = round.isOver() ? round.getTarget().getName() : "";

    SubmitGuessOutputData outputData = new SubmitGuessOutputData(win, guessResults,
      round.attemptsRemaining(), round.getZoomStep(), imageURL, correctCity, round);
    presenter.prepareSuccessView(outputData);
  }
}