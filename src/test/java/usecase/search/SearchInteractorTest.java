package usecase.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.FakeStockDataGateway;
import entity.Stock;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataGateway;
import usecase.shared.StubStockDataGateway;

class SearchInteractorTest {

  private final FakeSearchPresenter presenter = new FakeSearchPresenter();

  @Test
  void search_exactTicker_presentsThatStock() {
    run(new FakeStockDataGateway(), "AAPL");

    assertEquals(
        new SearchOutputData(
            "AAPL", List.of(new SearchOutputData.Result("AAPL", "Apple Inc.", "NASDAQ"))),
        presenter.success);
    assertEquals(1, presenter.calls);
  }

  @Test
  void search_severalMatches_keepsGatewayOrder() {
    run(new FakeStockDataGateway(), "n");

    assertEquals(5, presenter.success.results().size());
    assertEquals("NVDA", presenter.success.results().get(0).ticker());
  }

  @Test
  void search_queryWithSpaces_searchesAndReportsTrimmedQuery() {
    StubStockDataGateway gateway =
        StubStockDataGateway.returning(List.of(new Stock("AAPL", "Apple Inc.", "NASDAQ")));

    run(gateway, "  aapl  ");

    assertEquals(List.of("aapl"), gateway.searchQueries);
    assertEquals("aapl", presenter.success.query());
  }

  @Test
  void search_blankQuery_presentsEmptyQueryWithoutCallingGateway() {
    StubStockDataGateway gateway = StubStockDataGateway.returning(List.of());

    run(gateway, "   ");

    assertTrue(presenter.emptyQuery);
    assertTrue(gateway.searchQueries.isEmpty());
    assertEquals(1, presenter.calls);
  }

  @Test
  void search_nullQuery_presentsEmptyQuery() {
    run(StubStockDataGateway.returning(List.of()), null);

    assertTrue(presenter.emptyQuery);
  }

  @Test
  void search_noMatches_presentsNoResultsWithQuery() {
    run(new FakeStockDataGateway(), " xyzq ");

    assertEquals("xyzq", presenter.noResultsQuery);
    assertNull(presenter.success);
    assertEquals(1, presenter.calls);
  }

  @Test
  void search_dataServiceOffline_presentsUnavailableWithQuery() {
    run(StubStockDataGateway.offline(), "AAPL");

    assertEquals("AAPL", presenter.unavailableQuery);
    assertNull(presenter.success);
    assertEquals(1, presenter.calls);
  }

  private void run(StockDataGateway gateway, String query) {
    new SearchInteractor(gateway, presenter).execute(new SearchInputData(query));
  }

  /** Records what the interactor presented. */
  private static final class FakeSearchPresenter implements SearchOutputBoundary {
    SearchOutputData success;
    boolean emptyQuery;
    String noResultsQuery;
    String unavailableQuery;
    int calls;

    @Override
    public void prepareSuccessView(SearchOutputData outputData) {
      success = outputData;
      calls++;
    }

    @Override
    public void prepareEmptyQueryView() {
      emptyQuery = true;
      calls++;
    }

    @Override
    public void prepareNoResultsView(String query) {
      noResultsQuery = query;
      calls++;
    }

    @Override
    public void prepareUnavailableView(String query) {
      unavailableQuery = query;
      calls++;
    }
  }
}
