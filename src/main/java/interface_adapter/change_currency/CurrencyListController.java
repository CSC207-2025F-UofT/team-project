package interface_adapter.change_currency;
import use_case.change_currency.CurrencyListInputData;
import use_case.change_currency.CurrencyListInputDataBoundary;

import java.io.IOException;

public class CurrencyListController {

  private final CurrencyListInputDataBoundary inputBoundary;

  public CurrencyListController(CurrencyListInputDataBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(String source) throws IOException {
    CurrencyListInputData inputData = new CurrencyListInputData(source);
    inputBoundary.execute(inputData);
  }
}
