package use_case.submit_guess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.AnswerCity;
import entity.City;
import entity.Round;
import entity.RoundStatus;
import use_case.submit_guess.*;

class SubmitGuessInteractorTest {

  // Fake data access
  private static class FakeDataAccess implements SubmitGuessDataAccessInterface {
    private final Map<String, City> cities = new HashMap<>();
    private Round currentRound;

    void add(String key, City city) { cities.put(key, city); }

    @Override
    public City findCityByName(String name) { return cities.get(name); }

    @Override
    public Round getCurrentRound() { return currentRound; }

    @Override
    public void saveRound(Round round) { this.currentRound = round; }
  }

  // Fake presenter
  private static class RecordingPresenter implements SubmitGuessOutputBoundary {
    SubmitGuessOutputData success;
    String failure;
    int successCount;
    int failureCount;

    @Override
    public void prepareSuccessView(SubmitGuessOutputData outputData) {
      success = outputData;
      successCount++;
    }

    @Override
    public void prepareFailView(String message) {
      failure = message;
      failureCount++;
    }
  }

  private FakeDataAccess dataAccess;
  private RecordingPresenter presenter;
  private SubmitGuessInteractor interactor;
  private AnswerCity target;
  private Round round;

  @BeforeEach
  void setUp() {
    target = new AnswerCity("New York", "Statue of Liberty", 40.71, -74.0);
    dataAccess = new FakeDataAccess();
    dataAccess.add("new york", target);
    dataAccess.add("nyc", target);
    dataAccess.add("paris", new City("Paris", 48.86, 2.35));
    dataAccess.add("tokyo", new City("Tokyo", 35.68, 139.69));

    presenter = new RecordingPresenter();
    interactor = new SubmitGuessInteractor(dataAccess, presenter, (city, zoom) -> "test-url");
    round = new Round(target);
    dataAccess.saveRound(round);
  }

  private void guess(String text) {
    interactor.execute(new SubmitGuessInputData(text));
  }

  @Test
  void correctGuessWinsRound() {
    guess("New York");

    assertEquals(1, presenter.successCount);
    assertEquals(0, presenter.failureCount);
    assertTrue(presenter.success.isCorrectGuess());
    assertEquals(RoundStatus.WON, round.getStatus());
    assertEquals(Round.MAX_ATTEMPTS - 1, presenter.success.getGuessesRemaining());
    assertTrue(presenter.success.getPreviouslyGuessed().contains("New York"));
    assertEquals("", presenter.success.getImageURL());
    assertEquals("New York", presenter.success.getCorrectCityName());
  }

  @Test
  void wrongGuessKeepsRoundGoing() {
    guess("Paris");

    assertEquals(1, presenter.successCount);
    assertFalse(presenter.success.isCorrectGuess());
    assertEquals(RoundStatus.IN_PROGRESS, round.getStatus());
    assertEquals(Round.MAX_ATTEMPTS - 1, presenter.success.getGuessesRemaining());
    assertEquals("test-url", presenter.success.getImageURL());
  }

  @Test
  void lastWrongGuessLosesRound() {
    for (int i = 0; i < Round.MAX_ATTEMPTS; i++) {
      String name = "Wrong" + i;
      dataAccess.add(name.toLowerCase(), new City(name, i, i));
      guess(name);
    }

    assertEquals(Round.MAX_ATTEMPTS, presenter.successCount);
    assertEquals(0, presenter.failureCount);
    assertFalse(presenter.success.isCorrectGuess());
    assertEquals(0, presenter.success.getGuessesRemaining());
    assertEquals(RoundStatus.LOST, round.getStatus());
  }

  @Test
  void duplicateGuessIsRejected() {
    guess("Paris");
    guess("Paris");

    assertEquals(1, presenter.successCount);
    assertEquals(1, presenter.failureCount);
    assertEquals("City already guessed", presenter.failure);
    assertEquals(1, round.attemptsUsed());
  }

  @Test
  void unknownCityIsRejected() {
    guess("Atlantis");

    assertEquals("No city found", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
  }

  @Test
  void emptyGuessIsRejected() {
    guess("   ");

    assertEquals("Guess box empty", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
  }

  @Test
  void guessAfterRoundOverIsRejected() {
    round.endRound(false);

    guess("Paris");

    assertEquals("Round over", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
    assertNull(presenter.success);
  }

  @Test
  void aliasWithWhitespaceAndCaseResolvesAndWins() {
    guess("  NYC ");

    assertEquals(1, presenter.successCount);
    assertTrue(presenter.success.isCorrectGuess());
    assertTrue(presenter.success.getPreviouslyGuessed().contains("New York"));
    assertEquals(RoundStatus.WON, round.getStatus());
  }

  @Test
  void aliasAndCanonicalNameCountAsSameGuess() {
    dataAccess.add("big apple", target);
    round = new Round(new AnswerCity("Paris", "Eiffel Tower", 48.86, 2.35));
    dataAccess.saveRound(round);

    guess("New York");
    guess("nyc");

    assertEquals("City already guessed", presenter.failure);
    assertEquals(1, round.attemptsUsed());
  }
}