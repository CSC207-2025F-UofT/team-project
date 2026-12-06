package usecase.watchlist;

import entity.User;
import entity.Watchlist;
import java.util.Objects;
import java.util.Optional;
import usecase.shared.SessionHolder;
import usecase.shared.StockDataGateway;

/** Removes a stock from the logged-in user's watchlist. */
public class RemoveFromWatchlistInteractor implements RemoveFromWatchlistInputBoundary {

  /** Shown when nobody is logged in. */
  public static final String NOT_LOGGED_IN = ListWatchlistInteractor.NOT_LOGGED_IN;

  /** Shown when the stock isn't on the list; {@code %s} is the ticker. */
  public static final String NOT_ON = "%s isn't on your watchlist";

  /** Shown after removing; {@code %s} is the ticker. */
  public static final String REMOVED = "Removed %s from your watchlist";

  private final WatchlistDataAccessInterface dataAccess;
  private final WatchlistOutputBoundary presenter;
  private final WatchlistQuotes quotes;
  private final SessionHolder sessionHolder;

  /**
   * Creates the interactor.
   *
   * @param dataAccess reads and saves each user's watchlist
   * @param presenter receives the outcome
   * @param stockData gives each stock's current price
   * @param sessionHolder says who is logged in
   * @throws NullPointerException if any argument is null
   */
  public RemoveFromWatchlistInteractor(
      WatchlistDataAccessInterface dataAccess,
      WatchlistOutputBoundary presenter,
      StockDataGateway stockData,
      SessionHolder sessionHolder) {
    this.dataAccess = Objects.requireNonNull(dataAccess, "dataAccess");
    this.presenter = Objects.requireNonNull(presenter, "presenter");
    this.quotes = new WatchlistQuotes(stockData);
    this.sessionHolder = Objects.requireNonNull(sessionHolder, "sessionHolder");
  }

  @Override
  public void execute(WatchlistInputData inputData) {
    Optional<User> user = sessionHolder.currentUser();
    if (user.isEmpty()) {
      presenter.prepareFailView(NOT_LOGGED_IN);
      return;
    }
    String ticker = Watchlist.normalise(inputData.ticker());
    String userId = user.get().id();
    Watchlist watchlist = dataAccess.findWatchlist(userId);
    if (!watchlist.remove(ticker)) {
      presenter.prepareFailView(String.format(NOT_ON, ticker));
      return;
    }
    dataAccess.saveWatchlist(userId, watchlist);
    WatchlistOutputData output =
        new WatchlistOutputData(quotes.fetch(watchlist), String.format(REMOVED, ticker));
    // The user may have logged out (or someone else logged in) while the prices were
    // fetched. Showing them now would put the last user's watchlist back on screen.
    if (sessionHolder.isCurrentUser(userId)) {
      presenter.prepareSuccessView(output);
    }
  }
}
