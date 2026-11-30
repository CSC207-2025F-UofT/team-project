package use_case.change_currency;

import java.io.IOException;

public interface CurrencySymbolInputBoundary {

  void execute(CurrencySymbolInputData inputData) throws IOException;
}
