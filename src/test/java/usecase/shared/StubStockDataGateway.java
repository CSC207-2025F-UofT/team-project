package usecase.shared;

import entity.CompanyProfile;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A gateway for tests that need control the recorded fake can't give: it returns whatever search
 * results it was told to, or fails every call as if the data service were offline. It also
 * records the queries it was asked, so tests can check what reached the gateway.
 *
 * <p>Prefer {@code FakeStockDataGateway} when real-looking data is enough.
 */
public class StubStockDataGateway implements StockDataGateway {

  /** Every query passed to {@link #search}, in order. */
  public final List<String> searchQueries = new ArrayList<>();

  private final List<Stock> searchResults;
  private final boolean offline;

  private StubStockDataGateway(List<Stock> searchResults, boolean offline) {
    this.searchResults = List.copyOf(searchResults);
    this.offline = offline;
  }

  /** A gateway whose searches all return {@code results}. */
  public static StubStockDataGateway returning(List<Stock> results) {
    return new StubStockDataGateway(results, false);
  }

  /** A gateway whose every call throws {@link StockDataUnavailableException}. */
  public static StubStockDataGateway offline() {
    return new StubStockDataGateway(List.of(), true);
  }

  @Override
  public List<Stock> search(String query) throws StockDataUnavailableException {
    searchQueries.add(query);
    failIfOffline();
    return searchResults;
  }

  @Override
  public Quote getQuote(String ticker) throws StockDataUnavailableException {
    failIfOffline();
    throw new UnsupportedOperationException("Not stubbed");
  }

  @Override
  public CompanyProfile getProfile(String ticker) throws StockDataUnavailableException {
    failIfOffline();
    throw new UnsupportedOperationException("Not stubbed");
  }

  @Override
  public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to)
      throws StockDataUnavailableException {
    failIfOffline();
    throw new UnsupportedOperationException("Not stubbed");
  }

  private void failIfOffline() throws StockDataUnavailableException {
    if (offline) {
      throw new StockDataUnavailableException("Stub gateway is offline");
    }
  }
}
