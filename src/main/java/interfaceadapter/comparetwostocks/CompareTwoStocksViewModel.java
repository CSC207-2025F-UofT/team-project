package interfaceadapter.comparetwostocks;

import interfaceadapter.ViewModel;
import java.util.List;

/**
 * Stores the comparison and the stocks to compare with, for the Compare Two Stocks view.
 */
public class CompareTwoStocksViewModel extends ViewModel<CompareTwoStocksState> {
  public static final String OPTIONS_PROPERTY = "options";
  public static final String RESULT_PROPERTY = "comparison";

  // What the view is currently showing. They are set on the Swing thread and read by the
  // presenter, so that late results for earlier settings can be ignored.
  private volatile String currentTicker;
  private volatile Double amount;
  private volatile Integer historyYears;

  /** Creates the view model with no options and no comparison shown. */
  public CompareTwoStocksViewModel() {
    super("compare two stocks");
    setState(new CompareTwoStocksState(List.of(), null, null, null));
  }

  /**
   * Remembers the stock and estimate the user is now viewing, and removes any comparison or error
   * for the previous ones.
   *
   * @param currentTicker The ticker of the stock being viewed, or null if none is selected
   * @param amount The amount of the current estimate, or null if there is no estimate yet
   * @param historyYears The history length of the current estimate, or null if there is none
   */
  public synchronized void setParameters(String currentTicker, Double amount,
                                         Integer historyYears) {
    this.currentTicker = currentTicker;
    this.amount = amount;
    this.historyYears = historyYears;
    final CompareTwoStocksState current = getState();
    setState(new CompareTwoStocksState(current.getOptions(), current.getOptionsErrorMessage(),
            null, null));
    firePropertyChange(RESULT_PROPERTY);
  }

  public String getCurrentTicker() {
    return currentTicker;
  }

  public Double getAmount() {
    return amount;
  }

  public Integer getHistoryYears() {
    return historyYears;
  }
}
