package interface_adapter.change_currency;
import use_case.change_currency.CurrencyCalculatorInputData;
import use_case.change_currency.CurrencyCalculatorInputDataBoundary;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencyCalculatorController {

  private final CurrencyCalculatorInputDataBoundary inputBoundary;

  public CurrencyCalculatorController(CurrencyCalculatorInputDataBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(ArrayList<Float> listBalance) throws IOException {
    CurrencyCalculatorInputData inputData = new CurrencyCalculatorInputData(listBalance);
    inputBoundary.execute(inputData);
  }
}
