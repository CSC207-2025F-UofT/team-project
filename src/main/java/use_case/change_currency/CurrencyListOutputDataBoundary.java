package use_case.change_currency;

import java.io.IOException;

public interface CurrencyListOutputDataBoundary {
  void prepareSuccessView(CurrencyListOutputData outputData) throws IOException;
  void prepareFailView(String error);
}
