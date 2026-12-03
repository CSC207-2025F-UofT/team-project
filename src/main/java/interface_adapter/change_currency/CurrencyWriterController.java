package interface_adapter.change_currency;

import use_case.change_currency.CurrencyWriterInputData;
import use_case.change_currency.CurrencyWriterInputDataBoundary;

import java.io.IOException;

public class CurrencyWriterController {

  private final CurrencyWriterInputDataBoundary inputBoundary;

  public CurrencyWriterController(CurrencyWriterInputDataBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(int profileID, int accountID, String changedCurrency, String source) throws IOException {
    CurrencyWriterInputData inputData = new CurrencyWriterInputData(profileID, accountID, source, changedCurrency);
    inputBoundary.execute(inputData);
  }
}
