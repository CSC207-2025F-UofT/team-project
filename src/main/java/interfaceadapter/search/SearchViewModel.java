package interfaceadapter.search;

import interfaceadapter.ViewModel;
import interfaceadapter.ViewNames;

/** Holds what the search screen shows. The presenter updates it; the view listens. */
public class SearchViewModel extends ViewModel<SearchState> {

  /** Creates the view model in its before-first-search state. */
  public SearchViewModel() {
    super(ViewNames.SEARCH);
    setState(SearchState.initial());
  }
}
