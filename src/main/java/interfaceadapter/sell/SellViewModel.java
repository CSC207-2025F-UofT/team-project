package interfaceadapter.sell;

import interfaceadapter.ClearedOnLogout;
import interfaceadapter.ViewModel;
import interfaceadapter.ViewNames;
import java.util.Objects;

/**
 * Holds the trade ticket's state for selling shares. The sell presenter sets it, and the
 * trade ticket screen redraws whenever it changes.
 */
public class SellViewModel extends ViewModel<SellState> implements ClearedOnLogout {

  /** The screen this view model belongs to. */
  public static final String VIEW_NAME = ViewNames.TRADE_TICKET;

  /** The property name sent to listeners when the state changes. */
  public static final String STATE_PROPERTY = "state";

  /**
   * The property name sent when a user logs out. The ticket goes back to Buy and empties its
   * fields only on this signal, never on an ordinary empty state such as a fresh ticket.
   */
  public static final String CLEARED_PROPERTY = "cleared";

  /** Creates the view model with an empty ticket. */
  public SellViewModel() {
    super(VIEW_NAME);
    super.setState(SellState.EMPTY);
  }

  /**
   * Replaces the state and tells the screen to redraw.
   *
   * @param newState the new state
   * @throws NullPointerException if {@code newState} is null
   */
  @Override
  public void setState(SellState newState) {
    super.setState(Objects.requireNonNull(newState, "newState"));
    firePropertyChanged(STATE_PROPERTY);
  }

  /**
   * Empties the ticket and tells it to go back to Buy, so the next user doesn't see the last
   * user's sell or start on the Sell side.
   */
  @Override
  public void clearUserData() {
    setState(SellState.EMPTY);
    firePropertyChanged(CLEARED_PROPERTY);
  }
}
