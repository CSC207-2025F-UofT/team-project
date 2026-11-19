package usecase.search;

/** Runs a stock search. Called by the search controller. */
public interface SearchInputBoundary {

  /**
   * Searches for stocks matching the query and reports the outcome to the output boundary.
   *
   * @param inputData what the user typed
   */
  void execute(SearchInputData inputData);
}
