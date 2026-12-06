package usecase.buy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.InMemorySessionHolder;
import dataaccess.InMemoryUserDataAccessObject;
import entity.Account;
import entity.CommissionPolicy;
import entity.CompanyProfile;
import entity.FlatFeeCommission;
import entity.IdGenerator;
import entity.JournalEntryFactory;
import entity.LedgerAccount;
import entity.LedgerBalance;
import entity.Money;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import entity.User;
import entity.ZeroCommission;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

class BuyInteractorTest {

  private static final Instant NOW = Instant.parse("2026-11-28T14:30:00Z");

  private static final Money PRICE = Money.of("190.00");

  private final InMemoryUserDataAccessObject dataAccess = new InMemoryUserDataAccessObject();

  private final InMemorySessionHolder session = new InMemorySessionHolder();

  private final RecordingPresenter presenter = new RecordingPresenter();

  private final StubStockData stockData = new StubStockData();

  private final BuyInteractor interactor = interactorWith(dataAccess);

  // ---- Main flow ----

  @Test
  void execute_enoughCash_buysAndReportsTheNumbers() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("success"), presenter.calls);
    assertEquals(new BuyOutputData("AAPL", 10, PRICE, Money.of("1900.00"), Money.ZERO,
        Money.of("98100.00")), presenter.success);
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertTrue(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void execute_afterBuy_reportedCashEqualsLedgerCash() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: the ticket's done-when
    Money ledgerCash = LedgerBalance.balanceOf(
        LedgerAccount.CASH, dataAccess.findJournalEntries("acc-1"));
    assertEquals(ledgerCash, presenter.success.cashAfter());
  }

  @Test
  void execute_cashExactlyCoversCost_buys() {
    // Inputs
    logInWithCash("1900.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("success"), presenter.calls);
    assertEquals(Money.ZERO, presenter.success.cashAfter());
  }

  // ---- Commission ----

  @Test
  void execute_flatFee_chargesTheFeeOnTopOfTheShares() {
    // Inputs
    logInWithCash("100000.00");
    BuyInteractor flatFee = interactorWith(dataAccess, new FlatFeeCommission());

    // Action
    flatFee.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(new BuyOutputData("AAPL", 10, PRICE, Money.of("1904.95"),
        Money.of("4.95"), Money.of("98095.05")), presenter.success);
  }

  @Test
  void execute_flatFee_booksTheFeeAsCommissionExpense() {
    // Inputs
    logInWithCash("100000.00");
    BuyInteractor flatFee = interactorWith(dataAccess, new FlatFeeCommission());

    // Action
    flatFee.execute(new BuyInputData("order-1", "AAPL", 10));
    flatFee.execute(new BuyInputData("order-2", "AAPL", 1));

    // Assertion: one fee per trade, in the ledger
    List<entity.JournalEntry> entries = dataAccess.findJournalEntries("acc-1");
    assertEquals(Money.of("9.90"),
        LedgerBalance.balanceOf(LedgerAccount.COMMISSION_EXPENSE, entries));
    assertEquals(Money.of("2090.00"),
        LedgerBalance.balanceOf(LedgerAccount.INVESTMENTS_AT_COST, entries));
    assertEquals(presenter.success.cashAfter(),
        LedgerBalance.balanceOf(LedgerAccount.CASH, entries));
  }

  @Test
  void execute_zeroCommission_booksNoCommissionExpense() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(Money.ZERO, LedgerBalance.balanceOf(
        LedgerAccount.COMMISSION_EXPENSE, dataAccess.findJournalEntries("acc-1")));
  }

  @Test
  void execute_flatFeeAndCashOnlyCoversTheShares_rejects() {
    // Inputs
    logInWithCash("1900.00");
    BuyInteractor flatFee = interactorWith(dataAccess, new FlatFeeCommission());

    // Action
    flatFee.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: the fee counts in the cash check
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.NOT_ENOUGH_CASH, presenter.error);
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void execute_lowerCaseTickerWithSpaces_buysTheUpperCaseTicker() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "  aapl ", 10));

    // Assertion
    assertEquals("AAPL", presenter.success.ticker());
    assertEquals("AAPL", stockData.lastTicker);
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void execute_twoBuysOfTheSameStock_addsToThePosition() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));
    interactor.execute(new BuyInputData("order-2", "AAPL", 5));

    // Assertion
    assertEquals(List.of("success", "success"), presenter.calls);
    assertEquals(15L, account().getTotalTicketHeld("AAPL"));
  }

  // ---- Repeated order ids ----

  @Test
  void execute_sameOrderIdTwice_createsExactlyOneTrade() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: the ticket's done-when
    assertEquals(List.of("success", "alreadyProcessed"), presenter.calls);
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
    assertEquals(2, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void execute_storeRefusesIdAtSave_reportsAlreadyProcessed() {
    // Inputs: the store says the id is free at the start, but taken when saving, as when
    // another click with the same id is saved in between
    InMemoryUserDataAccessObject racing = new InMemoryUserDataAccessObject() {
      @Override
      public synchronized boolean existsByOrderId(String orderId) {
        return false;
      }
    };
    BuyInteractor racingInteractor = interactorWith(racing);
    logInWithCash(racing, "100000.00");
    racingInteractor.execute(new BuyInputData("order-1", "AAPL", 10));
    presenter.calls.clear();

    // Action
    racingInteractor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("alreadyProcessed"), presenter.calls);
    assertEquals(10L, racing.findAccountByUserId("user-1").orElseThrow()
        .getTotalTicketHeld("AAPL"));
  }

  @Test
  void execute_storeRefusesRejectedIdAtSave_reportsAlreadyProcessed() {
    // Inputs: same race, on the rejected path
    InMemoryUserDataAccessObject racing = new InMemoryUserDataAccessObject() {
      @Override
      public synchronized boolean existsByOrderId(String orderId) {
        return false;
      }
    };
    BuyInteractor racingInteractor = interactorWith(racing);
    logInWithCash(racing, "100.00");
    racingInteractor.execute(new BuyInputData("order-1", "AAPL", 10));
    presenter.calls.clear();

    // Action
    racingInteractor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("alreadyProcessed"), presenter.calls);
  }

  // ---- Rejected: not enough cash ----

  @Test
  void execute_notEnoughCash_rejectsAndSavesTheOrder() {
    // Inputs
    logInWithCash("1899.99");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.NOT_ENOUGH_CASH, presenter.error);
    assertTrue(dataAccess.existsByOrderId("order-1"));
    assertEquals(0L, account().getTotalTicketHeld("AAPL"));
    assertEquals(1, dataAccess.findJournalEntries("acc-1").size());
  }

  @Test
  void execute_repeatOfRejectedOrder_reportsAlreadyProcessed() {
    // Inputs
    logInWithCash("100.00");
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: the id is used up, even though the first attempt was rejected
    assertEquals(List.of("fail", "alreadyProcessed"), presenter.calls);
  }

  // ---- Failures: nothing is saved ----

  @Test
  void execute_priceUnavailable_failsAndSavesNothing() {
    // Inputs
    logInWithCash("100000.00");
    stockData.available = false;

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.PRICE_UNAVAILABLE, presenter.error);
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void execute_notLoggedIn_fails() {
    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.NOT_LOGGED_IN, presenter.error);
  }

  @Test
  void execute_userWithoutAccount_fails() {
    // Inputs: logged in, but nothing was saved for this user
    session.start(new User("user-1", "alice", "hash"));

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.NO_ACCOUNT, presenter.error);
  }

  @Test
  void execute_blankTicker_failsAndSavesNothing() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "   ", 10));

    // Assertion
    assertEquals(BuyInteractor.MISSING_TICKER, presenter.error);
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void execute_nullTicker_fails() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", null, 10));

    // Assertion
    assertEquals(BuyInteractor.MISSING_TICKER, presenter.error);
  }

  @Test
  void execute_zeroShares_failsAndSavesNothing() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 0));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.INVALID_AMOUNT, presenter.error);
    assertFalse(dataAccess.existsByOrderId("order-1"));
  }

  @Test
  void execute_negativeShares_fails() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", -3));

    // Assertion
    assertEquals(BuyInteractor.INVALID_AMOUNT, presenter.error);
  }

  @Test
  void execute_blankOrderId_fails() {
    // Inputs
    logInWithCash("100000.00");

    // Action
    interactor.execute(new BuyInputData(" ", "AAPL", 10));

    // Assertion
    assertEquals(List.of("fail"), presenter.calls);
    assertEquals(BuyInteractor.MISSING_ORDER_ID, presenter.error);
  }

  @Test
  void constructor_nullArgument_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new BuyInteractor(
        null, presenter, stockData, session, counter(), Clock.fixed(NOW, ZoneOffset.UTC),
        new ZeroCommission()));
  }

  // ---- Logging out while the price loads ----

  @Test
  void execute_loggedOutWhilePriceLoads_buysButPresentsNothing() {
    // Inputs
    logInWithCash("100000.00");
    stockData.whileFetching = session::clear;

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: the order Alice placed still goes through, but nothing reaches the screen
    assertEquals(List.of(), presenter.calls);
    assertEquals(10L, account().getTotalTicketHeld("AAPL"));
  }

  @Test
  void execute_otherUserLoggedInWhilePriceLoads_presentsNothing() {
    // Inputs
    logInWithCash("100000.00");
    stockData.whileFetching = () -> session.start(new User("user-2", "bob", "hash"));

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: Bob doesn't see Alice's confirmation or cash
    assertEquals(List.of(), presenter.calls);
  }

  @Test
  void execute_notEnoughCashAndLoggedOutWhilePriceLoads_presentsNothing() {
    // Inputs
    logInWithCash("10.00");
    stockData.whileFetching = session::clear;

    // Action
    interactor.execute(new BuyInputData("order-1", "AAPL", 10));

    // Assertion: still saved as rejected
    assertEquals(List.of(), presenter.calls);
    assertTrue(dataAccess.existsByOrderId("order-1"));
  }

  // ---- Helpers ----

  private BuyInteractor interactorWith(BuyDataAccessInterface store) {
    return interactorWith(store, new ZeroCommission());
  }

  private BuyInteractor interactorWith(BuyDataAccessInterface store, CommissionPolicy policy) {
    return new BuyInteractor(
        store, presenter, stockData, session, counter(), Clock.fixed(NOW, ZoneOffset.UTC),
        policy);
  }

  private void logInWithCash(String cash) {
    logInWithCash(dataAccess, cash);
  }

  /** Saves user-1 with account acc-1 and the given opening cash, and logs them in. */
  private void logInWithCash(InMemoryUserDataAccessObject store, String cash) {
    User user = new User("user-1", "alice", "hash");
    store.saveNewUser(user, new Account("acc-1", "user-1"),
        JournalEntryFactory.forOpeningDeposit("entry-0", "acc-1", NOW, Money.of(cash)));
    session.start(user);
  }

  private Account account() {
    return dataAccess.findAccountByUserId("user-1").orElseThrow();
  }

  /** Gives ids id-1, id-2, and so on, so tests are repeatable. */
  private static IdGenerator counter() {
    int[] next = {0};
    return () -> "id-" + ++next[0];
  }

  /** Records which output method was called, and with what. */
  private static final class RecordingPresenter implements BuyOutputBoundary {
    private final List<String> calls = new ArrayList<>();
    private BuyOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(BuyOutputData outputData) {
      calls.add("success");
      success = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      calls.add("fail");
      error = message;
    }

    @Override
    public void prepareAlreadyProcessedView() {
      calls.add("alreadyProcessed");
    }
  }

  /** Quotes every stock at $190.00, or fails when {@code available} is false. */
  private static final class StubStockData implements StockDataGateway {
    /** Runs during each quote request, to change the session while the price loads. */
    private Runnable whileFetching = () -> { };
    private boolean available = true;
    private String lastTicker;

    @Override
    public Quote getQuote(String ticker) throws StockDataUnavailableException {
      whileFetching.run();
      lastTicker = ticker;
      if (!available) {
        throw new StockDataUnavailableException("Price service is down");
      }
      return new Quote(ticker, PRICE, PRICE, PRICE, PRICE, PRICE, NOW);
    }

    @Override
    public List<Stock> search(String query) {
      throw new UnsupportedOperationException();
    }

    @Override
    public CompanyProfile getProfile(String ticker) {
      throw new UnsupportedOperationException();
    }

    @Override
    public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to) {
      throw new UnsupportedOperationException();
    }
  }
}
