package usecase.portfolio;

import entity.Account;
import entity.JournalEntry;
import entity.LedgerAccount;
import entity.LedgerBalance;
import entity.Money;
import entity.Position;
import entity.Quote;
import entity.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import usecase.shared.SessionHolder;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * Shows the logged-in user what they own and how it is doing: their cash, each holding with
 * its adjusted cost base, latest price, market value and unrealized profit or loss, and the
 * totals.
 *
 * <p>Cash is never stored; it is calculated from the ledger, like the buy and sell use cases
 * do. The cost of each holding comes from its {@link Position}, which adds the cost of every
 * purchase and takes off a proportional share on every sale. Prices come from the stock data
 * gateway, one quote per holding. If a quote can't be fetched, that holding is counted at what
 * was paid for it and named in the result, so the rest of the portfolio still shows.
 *
 * <p>Total value = cash + market value of the holdings.
 */
public class PortfolioInteractor implements PortfolioInputBoundary {

  /** Shown when nobody is logged in. */
  public static final String NOT_LOGGED_IN = "Please log in to see your portfolio.";

  /** Shown when the logged-in user has no trading account. */
  public static final String NO_ACCOUNT = "No account was found for this user.";

  private final PortfolioDataAccessInterface dataAccess;
  private final PortfolioOutputBoundary presenter;
  private final StockDataGateway stockData;
  private final SessionHolder sessionHolder;

  /**
   * Creates the interactor.
   *
   * @param dataAccess where the account and its journal entries are read from
   * @param presenter where the result is sent
   * @param stockData where the latest prices come from
   * @param sessionHolder tells whose portfolio to show
   * @throws NullPointerException if any argument is null
   */
  public PortfolioInteractor(
      PortfolioDataAccessInterface dataAccess,
      PortfolioOutputBoundary presenter,
      StockDataGateway stockData,
      SessionHolder sessionHolder) {
    this.dataAccess = Objects.requireNonNull(dataAccess, "dataAccess");
    this.presenter = Objects.requireNonNull(presenter, "presenter");
    this.stockData = Objects.requireNonNull(stockData, "stockData");
    this.sessionHolder = Objects.requireNonNull(sessionHolder, "sessionHolder");
  }

  @Override
  public void execute() {
    Optional<User> user = sessionHolder.currentUser();
    if (user.isEmpty()) {
      presenter.prepareFailView(NOT_LOGGED_IN);
      return;
    }
    String userId = user.get().id();
    Optional<Account> found = dataAccess.findAccountByUserId(userId);
    if (found.isEmpty()) {
      presenter.prepareFailView(NO_ACCOUNT);
      return;
    }
    Account account = found.get();

    List<JournalEntry> entries = dataAccess.findJournalEntries(account.getId());
    Money cash = LedgerBalance.balanceOf(LedgerAccount.CASH, entries);
    Money deposited = LedgerBalance.balanceOf(LedgerAccount.CONTRIBUTED_CAPITAL, entries);
    Money realized = LedgerBalance.balanceOf(LedgerAccount.REALIZED_GAINS, entries);

    List<PortfolioOutputData.Holding> holdings = new ArrayList<>();
    List<String> unpriced = new ArrayList<>();
    Money stocksValue = Money.ZERO;
    Money totalCost = Money.ZERO;
    Money todayChange = Money.ZERO;
    // Sorted by ticker so the table doesn't jump around between loads.
    for (String ticker : new TreeSet<>(account.getAllPositions().keySet())) {
      Position position = account.getPosition(ticker);
      if (position == null || position.isEmpty()) {
        continue;
      }
      PortfolioOutputData.Holding holding = toHolding(position);
      if (!holding.isPriced()) {
        unpriced.add(ticker);
      } else {
        todayChange = todayChange.add(holding.todayChange());
      }
      holdings.add(holding);
      stocksValue = stocksValue.add(holding.marketValue());
      totalCost = totalCost.add(holding.totalCost());
    }

    Money unrealized = stocksValue.subtract(totalCost);
    Money totalValue = cash.add(stocksValue);
    Money allTime = totalValue.subtract(deposited);
    PortfolioOutputData output = new PortfolioOutputData(
        holdings, cash, stocksValue, totalCost, unrealized, percentOf(unrealized, totalCost),
        todayChange, percentOf(todayChange, totalValue.subtract(todayChange)), totalValue,
        allTime, percentOf(allTime, deposited), realized, unpriced);

    // The user may have logged out (or someone else logged in) while the prices were
    // fetched in the background. Showing them now would put the last user's money on screen.
    if (!isStillLoggedIn(userId)) {
      return;
    }
    presenter.prepareSuccessView(output);
  }

  /** Values one position at its latest price, or at cost if the price can't be fetched. */
  private PortfolioOutputData.Holding toHolding(Position position) {
    String ticker = position.getTicker();
    long quantity = position.getQuantity();
    Money cost = position.getTotalCost();
    Quote quote;
    try {
      quote = stockData.getQuote(ticker);
    } catch (StockDataUnavailableException e) {
      return new PortfolioOutputData.Holding(
          ticker, quantity, position.getAverageCost(), cost, null, cost, null, null, null);
    }
    Money marketValue = times(quote.price(), quantity);
    Money gain = marketValue.subtract(cost);
    return new PortfolioOutputData.Holding(
        ticker, quantity, position.getAverageCost(), cost, quote.price(), marketValue,
        times(quote.change(), quantity), gain, percentOf(gain, cost));
  }

  private boolean isStillLoggedIn(String userId) {
    return sessionHolder.currentUser().map(User::id).filter(userId::equals).isPresent();
  }

  /** An amount times a number of shares. Throws rather than overflow. */
  private static Money times(Money amount, long quantity) {
    return Money.ofCents(Math.multiplyExact(amount.toCents(), quantity));
  }

  /**
   * Returns {@code part} as a percentage of {@code whole}, rounded to two decimal places, for
   * example 1.09 for 1.09%. Returns 0 when {@code whole} is not above zero, so an empty
   * portfolio shows 0.00% rather than failing.
   */
  static BigDecimal percentOf(Money part, Money whole) {
    if (!whole.isPositive()) {
      return BigDecimal.ZERO.setScale(2);
    }
    return BigDecimal.valueOf(part.toCents())
        .movePointRight(2)
        .divide(BigDecimal.valueOf(whole.toCents()), 2, RoundingMode.HALF_EVEN);
  }
}
