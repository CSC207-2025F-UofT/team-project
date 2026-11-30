package use_case.change_currency;

import java.io.IOException;

public interface CurrencySymbolOutputBoundary {
  void prepareSuccessView(CurrencySymbolOutputData outputData) throws IOException;
  void prepareFailView(String error);
}
