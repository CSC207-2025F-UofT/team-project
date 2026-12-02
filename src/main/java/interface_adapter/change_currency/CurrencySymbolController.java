package interface_adapter.change_currency;

import use_case.change_currency.CurrencySymbolInputBoundary;
import use_case.change_currency.CurrencySymbolInputData;

import java.io.IOException;

public class CurrencySymbolController {

  private CurrencySymbolInputBoundary inputBoundary;

  public CurrencySymbolController(CurrencySymbolInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(String source, String currencyCode) throws IOException {
    CurrencySymbolInputData inputData = new CurrencySymbolInputData(source, currencyCode);
    inputBoundary.execute(inputData);
  }
}
