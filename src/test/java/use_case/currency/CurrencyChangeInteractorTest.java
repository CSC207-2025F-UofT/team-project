package use_case.currency;

import data_access.InMemoryCurrencyChangeDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.change_currency.ChangeCurrencyInputData;
import use_case.change_currency.ChangeCurrencyInteractor;
import use_case.change_currency.ChangeCurrencyOutputBoundary;
import use_case.change_currency.ChangeCurrencyOutputData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


public class CurrencyChangeInteractorTest {
  private InMemoryCurrencyChangeDataAccessObject testData;

  private static class OutputRecorder implements ChangeCurrencyOutputBoundary {

    ChangeCurrencyOutputData success;
    String failure;

    @Override
    public void present(ChangeCurrencyOutputData data) {
      this.success = data;
    }

    @Override
    public void presentError(String error) {
      this.failure = error;
    }
  }

  @BeforeEach
  public void setUpData() {
    InMemoryCurrencyChangeDataAccessObject testData = new InMemoryCurrencyChangeDataAccessObject();

    String[] currencies = {"CAD", "USD", "EUR", "GBP", "JPY"};
    String[] symbols = {"$", "US$", "€", "£", "¥"};

    for (int i = 0; i < currencies.length; i++) {
      testData.setCurrencySymbol(currencies[i], symbols[i]);
    }

    LocalDate[] dates = {
        LocalDate.of(2026, 11, 1),
        LocalDate.of(2026, 11, 2),
        LocalDate.of(2026, 11, 3),
        LocalDate.of(2026, 11, 4),
        LocalDate.of(2026, 11, 5),
        LocalDate.of(2026, 11, 6),
        LocalDate.of(2026, 11, 7),
        LocalDate.of(2026, 11, 8),
        LocalDate.of(2026, 11, 9),
        LocalDate.of(2026, 11, 10),
        LocalDate.of(2026, 11, 11),
        LocalDate.of(2026, 11, 12),
        LocalDate.of(2026, 11, 13),
        LocalDate.of(2026, 11, 14),
        LocalDate.of(2026, 11, 15),
        LocalDate.of(2026, 11, 16),
        LocalDate.of(2026, 11, 17),
        LocalDate.of(2026, 11, 18),
        LocalDate.of(2026, 11, 19),
        LocalDate.of(2026, 11, 20),
        LocalDate.of(2026, 11, 21),
        LocalDate.of(2026, 11, 22),
        LocalDate.of(2026, 11, 23),
        LocalDate.of(2026, 11, 24),
        LocalDate.of(2026, 11, 25),
        LocalDate.of(2026, 11, 26),
        LocalDate.of(2026, 11, 27),
        LocalDate.of(2026, 11, 28),
        LocalDate.of(2026, 11, 29),
        LocalDate.of(2026, 11, 30)
    };

    int[] profileIDs = {
        1, 1, 1, 1,
        2, 2, 2, 2,
        3, 3, 3, 3,
        4, 4, 4, 4,
        5, 5, 5, 5
    };

    String[] accounts = {
        "Personal Chequing",
        "Personal Savings",
        "Emergency Fund",
        "Travel Savings",
        "Business Chequing",
        "Business Savings",
        "Cash Wallet",
        "Vacation Fund",
        "Education Savings",
        "Retirement Savings",
        "Daily Expenses",
        "Joint Chequing",
        "Joint Savings",
        "Foreign Currency Account",
        "House Savings",
        "Car Savings",
        "Entertainment Fund",
        "Grocery Fund",
        "Investment Savings",
        "General Savings"
    };

    String[] accountCurrencies = {
        "CAD", "USD", "CAD", "EUR",
        "GBP", "USD", "JPY", "EUR",
        "CAD", "GBP", "USD", "CAD",
        "EUR", "JPY", "CAD", "GBP",
        "USD", "CAD", "EUR", "JPY"
    };

    for (int i = 0; i < accounts.length; i++) {
      testData.setAccountCurrencies(profileIDs[i],accounts[i], accountCurrencies[i]);
    }

    BigDecimal[][] rates = {
        {
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00"),
            new BigDecimal("1.00"), new BigDecimal("1.00")
        },
        {
            new BigDecimal("1.4012"), new BigDecimal("1.4035"),
            new BigDecimal("1.3982"), new BigDecimal("1.4056"),
            new BigDecimal("1.4102"), new BigDecimal("1.4089"),
            new BigDecimal("1.4123"), new BigDecimal("1.4098"),
            new BigDecimal("1.4156"), new BigDecimal("1.4182"),
            new BigDecimal("1.4201"), new BigDecimal("1.4167"),
            new BigDecimal("1.4134"), new BigDecimal("1.4092"),
            new BigDecimal("1.4058"), new BigDecimal("1.4023"),
            new BigDecimal("1.4076"), new BigDecimal("1.4112"),
            new BigDecimal("1.4145"), new BigDecimal("1.4198"),
            new BigDecimal("1.4231"), new BigDecimal("1.4256"),
            new BigDecimal("1.4212"), new BigDecimal("1.4189"),
            new BigDecimal("1.4152"), new BigDecimal("1.4128"),
            new BigDecimal("1.4095"), new BigDecimal("1.4136"),
            new BigDecimal("1.4172"), new BigDecimal("1.4205")
        },
        {
            new BigDecimal("1.5123"), new BigDecimal("1.5156"),
            new BigDecimal("1.5098"), new BigDecimal("1.5082"),
            new BigDecimal("1.5145"), new BigDecimal("1.5192"),
            new BigDecimal("1.5223"), new BigDecimal("1.5189"),
            new BigDecimal("1.5256"), new BigDecimal("1.5281"),
            new BigDecimal("1.5312"), new BigDecimal("1.5278"),
            new BigDecimal("1.5245"), new BigDecimal("1.5213"),
            new BigDecimal("1.5182"), new BigDecimal("1.5146"),
            new BigDecimal("1.5198"), new BigDecimal("1.5234"),
            new BigDecimal("1.5267"), new BigDecimal("1.5302"),
            new BigDecimal("1.5345"), new BigDecimal("1.5378"),
            new BigDecimal("1.5332"), new BigDecimal("1.5298"),
            new BigDecimal("1.5256"), new BigDecimal("1.5221"),
            new BigDecimal("1.5189"), new BigDecimal("1.5243"),
            new BigDecimal("1.5287"), new BigDecimal("1.5321")
        },
        {
            new BigDecimal("1.8023"), new BigDecimal("1.8067"),
            new BigDecimal("1.7989"), new BigDecimal("1.8056"),
            new BigDecimal("1.8123"), new BigDecimal("1.8178"),
            new BigDecimal("1.8201"), new BigDecimal("1.8165"),
            new BigDecimal("1.8234"), new BigDecimal("1.8289"),
            new BigDecimal("1.8312"), new BigDecimal("1.8267"),
            new BigDecimal("1.8223"), new BigDecimal("1.8189"),
            new BigDecimal("1.8145"), new BigDecimal("1.8098"),
            new BigDecimal("1.8156"), new BigDecimal("1.8212"),
            new BigDecimal("1.8245"), new BigDecimal("1.8298"),
            new BigDecimal("1.8345"), new BigDecimal("1.8389"),
            new BigDecimal("1.8321"), new BigDecimal("1.8276"),
            new BigDecimal("1.8234"), new BigDecimal("1.8198"),
            new BigDecimal("1.8152"), new BigDecimal("1.8206"),
            new BigDecimal("1.8257"), new BigDecimal("1.8312")
        },
        {
            new BigDecimal("0.00912"), new BigDecimal("0.00915"),
            new BigDecimal("0.00908"), new BigDecimal("0.00911"),
            new BigDecimal("0.00918"), new BigDecimal("0.00921"),
            new BigDecimal("0.00924"), new BigDecimal("0.00919"),
            new BigDecimal("0.00926"), new BigDecimal("0.00928"),
            new BigDecimal("0.00931"), new BigDecimal("0.00927"),
            new BigDecimal("0.00923"), new BigDecimal("0.00920"),
            new BigDecimal("0.00916"), new BigDecimal("0.00913"),
            new BigDecimal("0.00917"), new BigDecimal("0.00922"),
            new BigDecimal("0.00925"), new BigDecimal("0.00929"),
            new BigDecimal("0.00932"), new BigDecimal("0.00935"),
            new BigDecimal("0.00930"), new BigDecimal("0.00927"),
            new BigDecimal("0.00924"), new BigDecimal("0.00921"),
            new BigDecimal("0.00918"), new BigDecimal("0.00923"),
            new BigDecimal("0.00926"), new BigDecimal("0.00930")
        }
    };
    testData.setExchangeRates(currencies, rates, dates);
    this.testData = testData;
  }

  public InMemoryCurrencyChangeDataAccessObject getTestData() {
    return this.testData;
  }

  @Test
  void updateCurrencySuccessTest() {
    assertEquals("USD", testData.getAccountCurrency(1, "Personal Savings"));

    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.UPDATE_ACCOUNT_CURRENCY, 1, "Personal Savings", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.success);
    assertNull(recorder.failure);

    assertEquals("JPY", testData.getAccountCurrency(1, "Personal Savings"));
  }

  @Test
  void updateCurrencyFailTest() {
    assertEquals("USD", testData.getAccountCurrency(1, "Personal Savings"));

    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.UPDATE_ACCOUNT_CURRENCY, 1, "Personal Savings", "FAIL", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.failure);
    assertNull(recorder.success);

    assertEquals("USD", testData.getAccountCurrency(1, "Personal Savings"));
  }

  @Test
  void loadSymbolFailureTest() {
    assertEquals("US$", testData.getSymbol("USD"));
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_SYMBOL, 1, "Personal Savings", "FAIL", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.failure);
    assertNull(recorder.success);
    assertEquals("US$", testData.getSymbol("USD"));
  }

  @Test
  void loadSymbolSuccessTest() {
    assertEquals("US$", testData.getSymbol("USD"));
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_SYMBOL, 1, "Personal Savings", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.success);
    assertNull(recorder.failure);
    assertEquals("¥", recorder.success.getSymbol());
  }

  @Test
  void loadCurrencyCodes() {
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_CURRENCY_CODES, 1, "Personal Savings", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.success);
    assertNull(recorder.failure);
    assertEquals(5, recorder.success.getCurrencyCodes().length);
    assertEquals(Set.of("CAD", "USD", "EUR", "GBP", "JPY"), new HashSet<>(Arrays.asList(recorder.success.getCurrencyCodes())));
  }

  @Test
  void loadAccountCurrencySuccess() {
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_ACCOUNT_CURRENCY, 1, "Personal Savings", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.success);
    assertNull(recorder.failure);
    assertEquals("USD", recorder.success.getAccountCurrency());
    assertEquals("USD", testData.getAccountCurrency(1, "Personal Savings"));
  }

  @Test
  void loadAccountCurrencyFailure() {
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_ACCOUNT_CURRENCY, 99, "DOES NOT EXIST", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.failure);
    assertNull(recorder.success);
  }

  @Test
  void loadExchangeRateSuccess() {
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_EXCHANGE_RATE_RANGE, 1, "Personal Savings", "JPY", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.success);
    assertNull(recorder.failure);
    assertEquals(new BigDecimal("0.00926"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 9)));
    assertEquals(new BigDecimal("0.00928"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 10)));
    assertEquals(new BigDecimal("0.00931"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 11)));
    assertEquals(new BigDecimal("0.00927"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 12)));
    assertEquals(new BigDecimal("0.00923"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 13)));
    assertEquals(new BigDecimal("0.00920"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 14)));
    assertEquals(new BigDecimal("0.00916"), recorder.success.getExchangeRates().get(LocalDate.of(2026, 11, 15)));
    assertEquals(7, recorder.success.getExchangeRates().size());
  }

  @Test
  void loadExchangeRateFailure() {
    OutputRecorder recorder = new OutputRecorder();
    ChangeCurrencyInteractor interactor = new ChangeCurrencyInteractor(testData, recorder);

    ChangeCurrencyInputData inputData = new ChangeCurrencyInputData(ChangeCurrencyInputData.Action.LOAD_EXCHANGE_RATE_RANGE, 1, "Personal Savings", "FAIL", LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 15));
    interactor.execute(inputData);

    assertNotNull(recorder.failure);
    assertNull(recorder.success);
  }
}
