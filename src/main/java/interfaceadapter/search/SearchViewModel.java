package interfaceadapter.search;

import interfaceadapter.ClearedOnLogout;
import interfaceadapter.ViewModel;
import interfaceadapter.ViewNames;

/** Holds what the search screen shows. The presenter updates it; the view listens. */
public class SearchViewModel extends ViewModel<SearchState> implements ClearedOnLogout {

  /** Creates the view model in its before-first-search state. */
  public SearchViewModel() {
    super(ViewNames.SEARCH);
    setState(SearchState.initial());
  }

  /** Goes back to the before-first-search state, so the next user doesn't see this search. */
  @Override
  public void clearUserData() {
    setState(SearchState.initial());
    firePropertyChanged();
  }
}
