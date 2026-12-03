package use_case.log_expense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryTripDataAccessObject;
import entity.ExpenseCategory;
import entity.Trip;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.exchange_rate.ExchangeRateDataAccessInterface;
import use_case.exchange_rate.ExchangeRateUnavailableException;

class LogExpenseInteractorTest {

  private static final String TRIP_ID = "tokyo-trip";
  private static final String PARIS_ID = "paris-trip";
  private static final LocalDate START = LocalDate.of(2027, 2, 13);
  private static final LocalDate END = LocalDate.of(2027, 2, 19);

  private TestTripDao tripDao;

  private static class TestTripDao extends InMemoryTripDataAccessObject
      implements LogExpenseDataAccessInterface {}

  @BeforeEach
  void setUp() {
    tripDao = new TestTripDao();
    final Trip trip =
        new Trip(TRIP_ID, "Tokyo Reading Week", "Tokyo", START, END, "CAD", 250.0, "tamima");
    trip.addMember("jadyn");
    tripDao.saveTrip(trip);
    tripDao.setCurrentTripId(TRIP_ID);
  }

  // ----- execute: success -----

  @Test
  void successForeignCurrencyTest() {
    final ExchangeRateDataAccessInterface rateGateway =
        new ExchangeRateDataAccessInterface() {
          @Override
          public double getRate(String fromCurrency, String toCurrency) {
            assertEquals("JPY", fromCurrency);
            assertEquals("CAD", toCurrency);
            return 0.008951;
          }

          @Override
          public List<String> getSupportedCurrencies() {
            return List.of("CAD", "JPY", "USD");
          }
        };

    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, rateGateway, presenter)
        .execute(input(TRIP_ID, "Taxi", "9000", "JPY", "Transport", "2027-02-13", "tamima"));

    assertNull(presenter.error);
    final LogExpenseOutputData outputData = presenter.saved;
    assertEquals(TRIP_ID, outputData.getTripId());
    assertEquals("Tokyo Reading Week", outputData.getTripName());
    assertEquals("CAD", outputData.getHomeCurrency());
    assertEquals(1, outputData.getExpenses().size());
    final LogExpenseItem saved = outputData.getExpenses().get(0);
    assertEquals("Taxi", saved.getDescription());
    assertEquals(9000.0, saved.getAmount());
    assertEquals("JPY", saved.getCurrency());
    assertEquals(80.56, saved.getAmountInHomeCurrency());
    assertEquals("Transport", saved.getCategory());
    assertEquals("tamima", saved.getPayerUsername());
    assertEquals(ExpenseCategory.TRANSPORT, tripDao.getExpenses(TRIP_ID).get(0).getCategory());
  }

  @Test
  void successSameCurrencySkipsGatewayTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .execute(input("", "Flight", "1250", "cad", "Flight", "2027-02-13", "jadyn"));

    assertNull(presenter.error);
    assertEquals(1, presenter.saved.getExpenses().size());
    assertEquals(1250.0, presenter.saved.getExpenses().get(0).getAmountInHomeCurrency());
  }

  @Test
  void blankCategoryIsFiledUnderOtherTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .execute(input(TRIP_ID, "Umbrella", "12", "CAD", " ", "2027-02-14", "jadyn"));

    assertEquals("Other", presenter.saved.getExpenses().get(0).getCategory());
  }

  @Test
  void nullCategoryIsFiledUnderOtherTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .execute(input(TRIP_ID, "Umbrella", "12", "CAD", null, "2027-02-14", "jadyn"));

    assertEquals(ExpenseCategory.OTHER, tripDao.getExpenses(TRIP_ID).get(0).getCategory());
  }

  @Test
  void categoryMatchesIgnoringCaseTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .execute(input(TRIP_ID, "Hotel", "300", "CAD", "lodging", "2027-02-14", "jadyn"));

    assertEquals(ExpenseCategory.LODGING, tripDao.getExpenses(TRIP_ID).get(0).getCategory());
  }

  @Test
  void trimsDescriptionAndPayerTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .execute(input(TRIP_ID, "  Ramen  ", " 20 ", "CAD", "Food", " 2027-02-15 ", " jadyn "));

    final LogExpenseItem saved = presenter.saved.getExpenses().get(0);
    assertEquals("Ramen", saved.getDescription());
    assertEquals("jadyn", saved.getPayerUsername());
  }

  // ----- execute: failures -----

  @Test
  void failNoOpenTripTest() {
    tripDao.setCurrentTripId(null);
    assertEquals(
        "No trip is currently open.",
        failureFor(input("", "Taxi", "20", "CAD", "Food", "2027-02-13", "tamima")));
  }

  @Test
  void failUnknownTripIdTest() {
    assertEquals(
        "No trip is currently open.",
        failureFor(input("missing-trip", "Taxi", "20", "CAD", "Food", "2027-02-13", "tamima")));
  }

  @Test
  void failNullDescriptionTest() {
    assertEquals(
        "Description cannot be empty.",
        failureFor(input(TRIP_ID, null, "20", "CAD", "Food", "2027-02-13", "tamima")));
  }

  @Test
  void failInvalidAmountTest() {
    assertEquals(
        "Amount must be greater than 0.",
        failureFor(input(TRIP_ID, "Taxi", "0", "CAD", "Transport", "2027-02-13", "tamima")));
    assertEquals(0, tripDao.getExpenses(TRIP_ID).size());
  }

  @Test
  void failNegativeAmountTest() {
    assertEquals(
        "Amount must be greater than 0.",
        failureFor(input(TRIP_ID, "Taxi", "-5", "CAD", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failInfiniteAmountTest() {
    assertEquals(
        "Amount must be greater than 0.",
        failureFor(input(TRIP_ID, "Taxi", "Infinity", "CAD", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failNotANumberAmountTest() {
    assertEquals(
        "Amount must be greater than 0.",
        failureFor(input(TRIP_ID, "Taxi", "NaN", "CAD", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failBlankAmountTest() {
    assertEquals(
        "Amount must be a number.",
        failureFor(input(TRIP_ID, "Taxi", "  ", "CAD", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failNonNumericAmountAndEmptyDescriptionTest() {
    assertEquals(
        "Description cannot be empty.",
        failureFor(input(TRIP_ID, " ", "20", "CAD", "Food", "2027-02-13", "tamima")));
    assertEquals(
        "Amount must be a number.",
        failureFor(input(TRIP_ID, "Ramen", "abc", "CAD", "Food", "2027-02-13", "tamima")));
  }

  @Test
  void failBlankDateTest() {
    assertEquals(
        "Date must be in YYYY-MM-DD format.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", null, "tamima")));
  }

  @Test
  void failBadlyFormattedDateTest() {
    assertEquals(
        "Date must be in YYYY-MM-DD format.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", "13/02/2027", "tamima")));
  }

  @Test
  void failDateOutsideTripTest() {
    assertEquals(
        "That date is not part of this trip.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", "2027-03-01", "tamima")));
  }

  @Test
  void failBlankPayerTest() {
    assertEquals(
        "Paid by cannot be empty.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", "2027-02-13", "  ")));
  }

  @Test
  void failNullPayerTest() {
    assertEquals(
        "Paid by cannot be empty.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", "2027-02-13", null)));
  }

  @Test
  void failNonMemberPayerTest() {
    assertEquals(
        "stranger is not a member of this trip.",
        failureFor(input(TRIP_ID, "Taxi", "20", "CAD", "Transport", "2027-02-13", "stranger")));
  }

  @Test
  void failBlankCurrencyTest() {
    assertEquals(
        "Currency cannot be empty.",
        failureFor(input(TRIP_ID, "Taxi", "20", "", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failUnsupportedCurrencyTest() {
    assertEquals(
        "Currency ZZZ is not supported.",
        failureFor(input(TRIP_ID, "Taxi", "20", "ZZZ", "Transport", "2027-02-13", "tamima")));
  }

  @Test
  void failUnknownCategoryTest() {
    assertEquals(
        "Category Souvenirs is not supported.",
        failureFor(input(TRIP_ID, "Mug", "20", "CAD", "Souvenirs", "2027-02-13", "tamima")));
    assertEquals(0, tripDao.getExpenses(TRIP_ID).size());
  }

  @Test
  void failExchangeRateUnavailableTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(
            tripDao, throwingGateway("Could not reach the exchange rate service"), presenter)
        .execute(input(TRIP_ID, "Taxi", "9000", "JPY", "Transport", "2027-02-13", "tamima"));

    assertEquals("Couldn't get the exchange rate. Try again.", presenter.error);
    assertEquals(0, tripDao.getExpenses(TRIP_ID).size());
  }

  @Test
  void failExchangeRateWithoutMessageTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, throwingGateway(null), presenter)
        .execute(input(TRIP_ID, "Taxi", "9000", "JPY", "Transport", "2027-02-13", "tamima"));

    assertEquals("Couldn't get the exchange rate. Try again.", presenter.error);
  }

  @Test
  void failCurrencyTheRateServiceDoesNotSupportTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, throwingGateway("XAU is not supported"), presenter)
        .execute(input(TRIP_ID, "Gold", "1", "XAU", "Shopping", "2027-02-13", "tamima"));

    assertEquals("Currency XAU is not supported.", presenter.error);
  }

  @Test
  void failAmountThatRoundsToZeroTest() {
    assertEquals(
        "Converted amount must be greater than 0.",
        failureFor(input(TRIP_ID, "Gum", "0.001", "CAD", "Food", "2027-02-13", "tamima")));
  }

  @Test
  void failAmountThatConvertsToZeroTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, stubGateway(0.0), presenter)
        .execute(input(TRIP_ID, "Taxi", "9000", "JPY", "Transport", "2027-02-13", "tamima"));

    assertEquals("Converted amount must be greater than 0.", presenter.error);
    assertEquals(0, tripDao.getExpenses(TRIP_ID).size());
  }

  // ----- open -----

  @Test
  void openShowsOpenTripWhenUserIsMemberTest() {
    addParisTrip();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter).open("jadyn");

    assertEquals("jadyn", presenter.selected.getUsername());
    assertEquals(TRIP_ID, presenter.selected.getTripId());
    assertEquals(2, presenter.selected.getTripOptions().size());
    assertEquals(ExpenseCategory.values().length, presenter.selected.getCategories().size());
    assertEquals("Flight", presenter.selected.getCategories().get(0));
  }

  @Test
  void openFallsBackToFirstMemberTripWhenNotInOpenTripTest() {
    addParisTrip();
    tripDao.setCurrentTripId(TRIP_ID);
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter).open("amelia");

    assertEquals(PARIS_ID, presenter.selected.getTripId());
    assertEquals(1, presenter.selected.getTripOptions().size());
    assertEquals(PARIS_ID, tripDao.getCurrentTripId());
  }

  @Test
  void openWithNoOpenTripShowsFirstMemberTripTest() {
    tripDao.setCurrentTripId(null);
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter).open(" jadyn ");

    assertEquals("jadyn", presenter.selected.getUsername());
    assertEquals(TRIP_ID, presenter.selected.getTripId());
  }

  @Test
  void openForUserWithNoTripsDoesNotShowSomeoneElsesTripTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter).open("stranger");

    assertNull(presenter.selected);
    assertEquals("stranger", presenter.noTripUsername);
    assertEquals("No trip found. Create a trip first.", presenter.error);
  }

  @Test
  void openWithoutSignedInUserTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter).open(null);

    assertNull(presenter.selected);
    assertEquals("", presenter.noTripUsername);
    assertEquals("Log in to log an expense.", presenter.error);
  }

  @Test
  void openShowsTheTripsExpensesTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    final LogExpenseInteractor interactor = new LogExpenseInteractor(tripDao, NO_RATES, presenter);
    interactor.execute(input(TRIP_ID, "Ramen", "20", "CAD", "Food", "2027-02-15", "jadyn"));
    interactor.open("tamima");

    assertEquals(1, presenter.selected.getExpenses().size());
    assertEquals("Ramen", presenter.selected.getExpenses().get(0).getDescription());
  }

  // ----- selectTrip -----

  @Test
  void selectTripDefaultsToOpenTripAndListsMemberTripsTest() {
    addParisTrip();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("jadyn", ""));

    assertNotNull(presenter.selected);
    assertEquals(TRIP_ID, presenter.selected.getTripId());
    assertEquals(2, presenter.selected.getTripOptions().size());
  }

  @Test
  void selectTripSwitchesTripAndLogsToItTest() {
    addParisTrip();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("jadyn", PARIS_ID));

    assertEquals(PARIS_ID, presenter.selected.getTripId());
    assertEquals("Paris Summer", presenter.selected.getTripName());
    assertEquals("EUR", presenter.selected.getHomeCurrency());
    assertEquals(PARIS_ID, tripDao.getCurrentTripId());

    final RecordingPresenter savePresenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, savePresenter)
        .execute(input("", "Croissant", "4", "EUR", "Food", "2027-07-02", "jadyn"));
    assertEquals(PARIS_ID, savePresenter.saved.getTripId());
    assertEquals(1, tripDao.getExpenses(PARIS_ID).size());
    assertEquals(0, tripDao.getExpenses(TRIP_ID).size());
  }

  @Test
  void selectTripRejectsTripUserIsNotInTest() {
    addParisTrip();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("tamima", PARIS_ID));

    assertEquals("You are not a member of that trip.", presenter.error);
    assertEquals(TRIP_ID, tripDao.getCurrentTripId());
  }

  @Test
  void selectTripRejectsOpenTripUserIsNotInTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("stranger", TRIP_ID));

    assertNull(presenter.selected);
    assertEquals("You are not a member of that trip.", presenter.error);
  }

  @Test
  void selectTripWithoutUserIsRejectedTest() {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData(null, TRIP_ID));

    assertEquals("You are not a member of that trip.", presenter.error);
  }

  @Test
  void selectTripWithNoTripsFailsTest() {
    final TestTripDao emptyDao = new TestTripDao();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(emptyDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("jadyn", ""));

    assertEquals("No trip found. Create a trip first.", presenter.error);
  }

  @Test
  void selectTripTrimsRequestedIdTest() {
    addParisTrip();
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, NO_RATES, presenter)
        .selectTrip(new LogExpenseSelectTripInputData("jadyn", "  " + PARIS_ID + "  "));

    assertEquals(PARIS_ID, presenter.selected.getTripId());
    assertTrue(
        presenter.selected.getTripOptions().stream()
            .anyMatch(option -> "Paris Summer".equals(option.getName())));
  }

  // ----- helpers -----

  private static LogExpenseInputData input(
      String tripId,
      String description,
      String amount,
      String currency,
      String category,
      String date,
      String payer) {
    return new LogExpenseInputData(tripId, description, amount, currency, category, date, payer);
  }

  /** Runs {@code inputData} with a 1:1 rate and returns the failure message shown. */
  private String failureFor(LogExpenseInputData inputData) {
    final RecordingPresenter presenter = new RecordingPresenter();
    new LogExpenseInteractor(tripDao, stubGateway(1.0), presenter).execute(inputData);
    assertNull(presenter.saved, "Expected a failure but the expense was saved");
    assertNotNull(presenter.error);
    return presenter.error;
  }

  private void addParisTrip() {
    final Trip paris =
        new Trip(
            PARIS_ID,
            "Paris Summer",
            "Paris",
            LocalDate.of(2027, 7, 1),
            LocalDate.of(2027, 7, 10),
            "EUR",
            150.0,
            "jadyn");
    paris.addMember("amelia");
    tripDao.saveTrip(paris);
    tripDao.setCurrentTripId(TRIP_ID);
  }

  private static ExchangeRateDataAccessInterface stubGateway(double rate) {
    return new ExchangeRateDataAccessInterface() {
      @Override
      public double getRate(String fromCurrency, String toCurrency) {
        return rate;
      }

      @Override
      public List<String> getSupportedCurrencies() {
        return List.of("CAD", "JPY", "USD");
      }
    };
  }

  private static ExchangeRateDataAccessInterface throwingGateway(String message) {
    return new ExchangeRateDataAccessInterface() {
      @Override
      public double getRate(String fromCurrency, String toCurrency)
          throws ExchangeRateUnavailableException {
        throw new ExchangeRateUnavailableException(message);
      }

      @Override
      public List<String> getSupportedCurrencies() {
        return List.of();
      }
    };
  }

  /** A gateway that must not be asked for a rate (home-currency expenses or trip selection). */
  private static final ExchangeRateDataAccessInterface NO_RATES =
      throwingGateway("Should not be called");

  private static class RecordingPresenter implements LogExpenseOutputBoundary {
    private LogExpenseOutputData saved;
    private LogExpenseSelectTripOutputData selected;
    private String noTripUsername;
    private String error;

    @Override
    public void prepareSuccessView(LogExpenseOutputData outputData) {
      saved = outputData;
    }

    @Override
    public void prepareTripSelectedView(LogExpenseSelectTripOutputData outputData) {
      selected = outputData;
    }

    @Override
    public void prepareNoTripView(String username, String errorMessage) {
      noTripUsername = username;
      error = errorMessage;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}
