package interface_adapter.change_currency;

import use_case.change_currency.CurrencyConvertInputData;
import use_case.change_currency.CurrencyConvertInputDataBoundary;

import java.io.IOException;

public class CurrencyConvertController {

  private final CurrencyConvertInputDataBoundary inputBoundary;

  public CurrencyConvertController(CurrencyConvertInputDataBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(float balance, String defaultCurrency, String newCurrency, float exchangeRate) throws IOException {
    CurrencyConvertInputData inputData = new CurrencyConvertInputData(balance, defaultCurrency, newCurrency, exchangeRate);
    inputBoundary.execute(inputData);
  }



}
