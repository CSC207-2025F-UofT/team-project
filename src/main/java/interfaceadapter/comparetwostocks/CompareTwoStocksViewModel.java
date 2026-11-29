package interfaceadapter.comparetwostocks;

import interfaceadapter.ViewModel;
import java.util.List;

/**
 * Stores the comparison and the stocks to compare with, for the Compare Two Stocks view.
 */
public class CompareTwoStocksViewModel extends ViewModel<CompareTwoStocksState> {
  public static final String OPTIONS_PROPERTY = "options";
  public static final String RESULT_PROPERTY = "comparison";

  /** Creates the view model with no options and no comparison shown. */
  public CompareTwoStocksViewModel() {
    super("compare two stocks");
    setState(new CompareTwoStocksState(List.of(), null, null, null));
  }

  /** Removes any comparison or error, for example when the user views a different stock. */
  public void clearResult() {
    final CompareTwoStocksState current = getState();
    setState(new CompareTwoStocksState(current.getOptions(), current.getOptionsErrorMessage(),
            null, null));
    firePropertyChange(RESULT_PROPERTY);
  }
}
