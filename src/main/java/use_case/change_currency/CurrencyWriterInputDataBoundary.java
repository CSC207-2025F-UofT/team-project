package use_case.change_currency;

import java.io.IOException;

public interface CurrencyWriterInputDataBoundary {
  void execute (CurrencyWriterInputData inputData) throws IOException;
}
