package interfaceadapter.search;

import usecase.search.SearchInputBoundary;
import usecase.search.SearchInputData;

/** Passes searches from the search screen to the search use case. */
public class SearchController {

  private final SearchInputBoundary interactor;

  public SearchController(SearchInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Searches for stocks.
   *
   * @param query the text in the search field, as typed
   */
  public void search(String query) {
    interactor.execute(new SearchInputData(query));
  }
}
