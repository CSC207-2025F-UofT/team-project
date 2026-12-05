package interfaceadapter.watchlist;

import interfaceadapter.ClearedOnLogout;
import interfaceadapter.ViewModel;
import interfaceadapter.ViewNames;
import java.util.Objects;

/**
 * Holds the watchlist's state. The presenter sets it; the Dashboard panel and Stock detail's
 * watchlist button redraw whenever it changes.
 */
public class WatchlistViewModel extends ViewModel<WatchlistState> implements ClearedOnLogout {

  /** The screen this view model belongs to. */
  public static final String VIEW_NAME = ViewNames.DASHBOARD;

  /** The property name sent to listeners when the state changes. */
  public static final String STATE_PROPERTY = "state";

  /** Creates the view model with an empty list. */
  public WatchlistViewModel() {
    super(VIEW_NAME);
    super.setState(WatchlistState.EMPTY);
  }

  /**
   * Replaces the state and tells the screens to redraw.
   *
   * @param newState what to show
   * @throws NullPointerException if {@code newState} is null
   */
  @Override
  public void setState(WatchlistState newState) {
    super.setState(Objects.requireNonNull(newState, "newState"));
    firePropertyChanged(STATE_PROPERTY);
  }

  /** Forgets the user's watchlist, so the next user doesn't see it. */
  @Override
  public void clearUserData() {
    setState(WatchlistState.EMPTY);
  }
}
