package interfaceadapter.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.search.SearchOutputData;

class SearchPresenterTest {

  private SearchViewModel viewModel;
  private SearchPresenter presenter;
  private int changes;

  @BeforeEach
  void setUp() {
    viewModel = new SearchViewModel();
    viewModel.addPropertyChangeListener(e -> changes++);
    presenter = new SearchPresenter(viewModel);
  }

  @Test
  void newViewModel_showsPromptToSearch() {
    SearchState state = new SearchViewModel().getState();

    assertEquals("Search for a stock", state.messageTitle());
    assertFalse(state.hasResults());
  }

  @Test
  void success_severalResults_listsRowsWithPluralSummary() {
    presenter.prepareSuccessView(
        new SearchOutputData(
            "app",
            List.of(
                new SearchOutputData.Result("AAPL", "Apple Inc.", "NASDAQ"),
                new SearchOutputData.Result("APLE", "Apple Hospitality REIT", "NYSE"))));

    SearchState state = viewModel.getState();
    assertEquals(
        List.of(
            new SearchState.Row("AAPL", "Apple Inc.", "NASDAQ"),
            new SearchState.Row("APLE", "Apple Hospitality REIT", "NYSE")),
        state.results());
    assertEquals("2 results for “app”", state.summary());
    assertNull(state.messageTitle());
    assertEquals(1, changes);
  }

  @Test
  void success_oneResult_usesSingularSummary() {
    presenter.prepareSuccessView(
        new SearchOutputData(
            "AAPL", List.of(new SearchOutputData.Result("AAPL", "Apple Inc.", "NASDAQ"))));

    assertEquals("1 result for “AAPL”", viewModel.getState().summary());
  }

  @Test
  void emptyQuery_showsHowToSearch() {
    presenter.prepareEmptyQueryView();

    SearchState state = viewModel.getState();
    assertEquals("Type something to search", state.messageTitle());
    assertEquals("Enter a ticker like AAPL or a company name like Apple.", state.messageBody());
    assertFalse(state.retryable());
    assertEquals(1, changes);
  }

  @Test
  void noResults_namesTheQuery() {
    presenter.prepareNoResultsView("xyzq");

    SearchState state = viewModel.getState();
    assertEquals("No matches for “xyzq”", state.messageTitle());
    assertEquals("Check the spelling or try a company name.", state.messageBody());
    assertFalse(state.hasResults());
    assertFalse(state.retryable());
  }

  @Test
  void unavailable_offersRetryAndKeepsQuery() {
    presenter.prepareUnavailableView("AAPL");

    SearchState state = viewModel.getState();
    assertEquals("Data service offline", state.messageTitle());
    assertTrue(state.retryable());
    assertEquals("AAPL", state.query());
  }

  @Test
  void newSearch_afterResults_clearsOldResults() {
    presenter.prepareSuccessView(
        new SearchOutputData(
            "AAPL", List.of(new SearchOutputData.Result("AAPL", "Apple Inc.", "NASDAQ"))));

    presenter.prepareNoResultsView("xyzq");

    assertTrue(viewModel.getState().results().isEmpty());
    assertEquals("", viewModel.getState().summary());
  }
}
