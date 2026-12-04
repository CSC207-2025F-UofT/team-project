package interfaceadapter.comparetwostocks;

import java.util.List;
import usecase.comparetwostocks.CompareTwoStocksOutputData;

/**
 * The state shown by the Compare Two Stocks view.
 */
public class CompareTwoStocksState {
  private final List<String> options;
  private final String optionsErrorMessage;
  private final CompareTwoStocksOutputData result;
  private final String errorMessage;

  CompareTwoStocksState(List<String> options, String optionsErrorMessage,
                        CompareTwoStocksOutputData result, String errorMessage) {
    this.options = List.copyOf(options);
    this.optionsErrorMessage = optionsErrorMessage;
    this.result = result;
    this.errorMessage = errorMessage;
  }

  public List<String> getOptions() {
    return options;
  }

  public String getOptionsErrorMessage() {
    return optionsErrorMessage;
  }

  public CompareTwoStocksOutputData getResult() {
    return result;
  }

  public String getErrorMessage() {
    return errorMessage;
  }
}
