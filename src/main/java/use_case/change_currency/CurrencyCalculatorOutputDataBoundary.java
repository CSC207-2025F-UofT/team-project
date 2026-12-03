package use_case.change_currency;

import java.io.IOException;

public interface CurrencyCalculatorOutputDataBoundary {
  void prepareSuccessView(CurrencyCalculatorOutputData outputData) throws IOException;
  void prepareFailView(CurrencyCalculatorOutputData outputData) throws IOException;

}
