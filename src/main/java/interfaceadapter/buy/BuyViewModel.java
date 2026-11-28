package interfaceadapter.buy;

import interfaceadapter.ClearedOnLogout;
import interfaceadapter.ViewModel;
import interfaceadapter.ViewNames;
import java.util.Objects;

/**
 * Holds the trade ticket's state for buying shares. The buy presenter sets it, and the trade
 * ticket screen redraws whenever it changes.
 */
public class BuyViewModel extends ViewModel<BuyState> implements ClearedOnLogout {

  /** The screen this view model belongs to. */
  public static final String VIEW_NAME = ViewNames.TRADE_TICKET;

  /** The property name sent to listeners when the state changes. */
  public static final String STATE_PROPERTY = "state";

  /** Creates the view model with an empty ticket. */
  public BuyViewModel() {
    super(VIEW_NAME);
    super.setState(BuyState.EMPTY);
  }

  /**
   * Replaces the state and tells the screen to redraw.
   *
   * @param newState the new state
   * @throws NullPointerException if {@code newState} is null
   */
  @Override
  public void setState(BuyState newState) {
    super.setState(Objects.requireNonNull(newState, "newState"));
    firePropertyChanged(STATE_PROPERTY);
  }

  /** Empties the ticket, so the next user doesn't see the last user's buy. */
  @Override
  public void clearUserData() {
    setState(BuyState.EMPTY);
  }
}
