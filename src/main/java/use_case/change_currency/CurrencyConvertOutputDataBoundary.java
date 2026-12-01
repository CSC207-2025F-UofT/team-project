package use_case.change_currency;

import java.io.IOException;

public interface CurrencyConvertOutputDataBoundary {
  void prepareSuccessView(CurrencyConvertOutputData outputData) throws IOException;
  void prepareFailView(CurrencyConvertOutputData outputData) throws IOException;
}
