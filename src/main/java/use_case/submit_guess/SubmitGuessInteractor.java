package use_case.submit_guess;

import entity.City;
import entity.Round;
import use_case.MapImageProvider;

import java.util.LinkedHashSet;

public class SubmitGuessInteractor implements SubmitGuessInputBoundary {
  private final SubmitGuessDataAccessInterface dataAccess;
  private final SubmitGuessOutputBoundary presenter;
  private final MapImageProvider imageProvider;

  public SubmitGuessInteractor(SubmitGuessDataAccessInterface dataAccess,
                               SubmitGuessOutputBoundary presenter,
                               MapImageProvider imageProvider) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
    this.imageProvider = imageProvider;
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

    LinkedHashSet<String> guessedCities = new LinkedHashSet<>();
    for (City guessedCity : round.getGuesses()) {
      guessedCities.add(guessedCity.getName());
    }

    String correctCity = round.isOver() ? round.getTarget().getName() : "";

    SubmitGuessOutputData outputData = new SubmitGuessOutputData(win, guessedCities,
      round.attemptsRemaining(), round.getZoomStep(), imageURL, correctCity, round.isOver());
    presenter.prepareSuccessView(outputData);
  }
}