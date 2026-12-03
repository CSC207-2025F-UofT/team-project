package use_case.change_currency;

import java.io.IOException;

public interface CurrencyCalculatorInputDataBoundary {

  public void execute(CurrencyCalculatorInputData inputData) throws IOException;

}
