package interfaceadapter.search;

import java.util.ArrayList;
import java.util.List;
import usecase.search.SearchOutputBoundary;
import usecase.search.SearchOutputData;

/** Turns search outcomes into what the search screen shows. All user-facing wording is here. */
public class SearchPresenter implements SearchOutputBoundary {

  private final SearchViewModel viewModel;

  public SearchPresenter(SearchViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(SearchOutputData outputData) {
    List<SearchState.Row> rows = new ArrayList<>();
    for (SearchOutputData.Result result : outputData.results()) {
      rows.add(new SearchState.Row(result.ticker(), result.name(), result.exchange()));
    }
    int count = rows.size();
    String summary =
        count + (count == 1 ? " result" : " results") + " for “" + outputData.query() + "”";
    show(new SearchState(outputData.query(), rows, summary, null, null, false));
  }

  @Override
  public void prepareEmptyQueryView() {
    show(
        SearchState.message(
            "",
            "Type something to search",
            "Enter a ticker like AAPL or a company name like Apple.",
            false));
  }

  @Override
  public void prepareNoResultsView(String query) {
    show(
        SearchState.message(
            query,
            "No matches for “" + query + "”",
            "Check the spelling or try a company name.",
            false));
  }

  @Override
  public void prepareUnavailableView(String query) {
    show(
        SearchState.message(
            query,
            "Data service offline",
            "Stock data can't be reached right now. Try again in a moment.",
            true));
  }

  private void show(SearchState state) {
    viewModel.setState(state);
    viewModel.firePropertyChanged();
  }
}
