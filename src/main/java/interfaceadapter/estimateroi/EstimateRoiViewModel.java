package interfaceadapter.estimateroi;

import interfaceadapter.ViewModel;

/**
 * Stores the estimate shown by the Estimate ROI view.
 */
public class EstimateRoiViewModel extends ViewModel<EstimateRoiState> {
  public static final String STATE_PROPERTY = "estimate";

  /** The stock the user is viewing. It is set on the Swing thread and read by the presenter. */
  private volatile String currentTicker;

  /** Creates the view model with no estimate shown. */
  public EstimateRoiViewModel() {
    super("estimate roi");
    setState(new EstimateRoiState(null, null));
  }

  /**
   * Switches to a different stock: removes the previous stock's estimate or error, and remembers
   * the new stock so that late results for the previous one are ignored.
   *
   * @param ticker The ticker of the stock being viewed, or null if none is selected
   */
  public synchronized void setCurrentTicker(String ticker) {
    currentTicker = ticker;
    setState(new EstimateRoiState(null, null));
    firePropertyChange(STATE_PROPERTY);
  }

  public String getCurrentTicker() {
    return currentTicker;
  }
}
