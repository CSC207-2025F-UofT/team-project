package usecase.watchlist;

import entity.User;
import java.util.Objects;
import java.util.Optional;
import usecase.shared.SessionHolder;
import usecase.shared.StockDataGateway;

/**
 * Loads the logged-in user's watchlist with current prices. Each call asks for new quotes, so
 * calling it again is how the prices are refreshed.
 */
public class ListWatchlistInteractor implements ListWatchlistInputBoundary {

  /** Shown when nobody is logged in. */
  public static final String NOT_LOGGED_IN = "Please log in to use your watchlist";

  private final WatchlistDataAccessInterface dataAccess;
  private final WatchlistOutputBoundary presenter;
  private final WatchlistQuotes quotes;
  private final SessionHolder sessionHolder;

  /**
   * Creates the interactor.
   *
   * @param dataAccess reads each user's watchlist
   * @param presenter receives the watchlist
   * @param stockData gives each stock's current price
   * @param sessionHolder says who is logged in
   * @throws NullPointerException if any argument is null
   */
  public ListWatchlistInteractor(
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
  public void execute() {
    Optional<User> user = sessionHolder.currentUser();
    if (user.isEmpty()) {
      presenter.prepareFailView(NOT_LOGGED_IN);
      return;
    }
    String userId = user.get().id();
    WatchlistOutputData output =
        new WatchlistOutputData(quotes.fetch(dataAccess.findWatchlist(userId)), null);
    // The user may have logged out (or someone else logged in) while the prices were
    // fetched. Showing them now would put the last user's watchlist back on screen.
    if (sessionHolder.isCurrentUser(userId)) {
      presenter.prepareSuccessView(output);
    }
  }
}
