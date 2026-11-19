package usecase.search;

/**
 * Receives the outcome of a search. Exactly one method is called per search. Implemented by the
 * search presenter.
 */
public interface SearchOutputBoundary {

  /**
   * At least one stock matched.
   *
   * @param outputData the query and its results
   */
  void prepareSuccessView(SearchOutputData outputData);

  /** The query was empty or only spaces, so nothing was searched. */
  void prepareEmptyQueryView();

  /**
   * The search ran but nothing matched.
   *
   * @param query the query that was searched, trimmed
   */
  void prepareNoResultsView(String query);

  /**
   * The stock data service couldn't be reached, so the search couldn't run.
   *
   * @param query the query that was searched, trimmed
   */
  void prepareUnavailableView(String query);
}
