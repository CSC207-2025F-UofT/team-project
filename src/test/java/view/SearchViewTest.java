package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dataaccess.FakeStockDataGateway;
import interfaceadapter.search.SearchController;
import interfaceadapter.search.SearchPresenter;
import interfaceadapter.search.SearchViewModel;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.search.SearchInteractor;
import usecase.shared.StockDataGateway;
import usecase.shared.StubStockDataGateway;

/** Drives the search screen through its buttons, wired to the real interactor and presenter. */
class SearchViewTest {

  private final List<String> opened = new ArrayList<>();

  @Test
  void pressEnter_matchingQuery_listsResults() {
    SearchView view = screen(new FakeStockDataGateway());

    view.queryField().setText("aapl");
    view.queryField().postActionEvent();

    assertEquals(1, view.resultButtons().size());
    assertNull(view.messageTitle());
  }

  @Test
  void clickSearchButton_matchingQuery_listsResults() {
    SearchView view = screen(new FakeStockDataGateway());

    view.queryField().setText("n");
    view.searchButton().doClick(0);

    assertEquals(5, view.resultButtons().size());
  }

  @Test
  void clickResult_opensStockDetailForThatTicker() {
    SearchView view = screen(new FakeStockDataGateway());
    view.queryField().setText("apple");
    view.searchButton().doClick(0);

    view.resultButtons().get(0).doClick(0);

    assertEquals(List.of("AAPL"), opened);
  }

  @Test
  void search_emptyField_showsEmptySearchMessage() {
    SearchView view = screen(new FakeStockDataGateway());

    view.searchButton().doClick(0);

    assertEquals("Type something to search", view.messageTitle());
    assertTrue(view.resultButtons().isEmpty());
  }

  @Test
  void search_noMatches_showsNoMatchesMessage() {
    SearchView view = screen(new FakeStockDataGateway());

    view.queryField().setText("xyzq");
    view.searchButton().doClick(0);

    assertEquals("No matches for “xyzq”", view.messageTitle());
  }

  @Test
  void retry_afterOffline_searchesLastQueryAgain() {
    StubStockDataGateway gateway = StubStockDataGateway.offline();
    SearchView view = screen(gateway);
    view.queryField().setText("AAPL");
    view.searchButton().doClick(0);
    assertEquals("Data service offline", view.messageTitle());
    assertTrue(view.retryButton().isVisible());

    view.retryButton().doClick(0);

    assertEquals(List.of("AAPL", "AAPL"), gateway.searchQueries);
  }

  @Test
  void clearUserData_afterSearch_emptiesFieldAndResults() {
    SearchView view = screen(new FakeStockDataGateway());
    view.queryField().setText("aapl");
    view.searchButton().doClick(0);

    viewModel.clearUserData();

    assertEquals("", view.queryField().getText());
    assertTrue(view.resultButtons().isEmpty());
    assertEquals("Search for a stock", view.messageTitle());
  }

  private final SearchViewModel viewModel = new SearchViewModel();

  private SearchView screen(StockDataGateway gateway) {
    SearchView view = new SearchView(viewModel, opened::add);
    view.setSearchController(
        new SearchController(new SearchInteractor(gateway, new SearchPresenter(viewModel))));
    return view;
  }
}
