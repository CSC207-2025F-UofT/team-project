package use_case.change_currency;

import java.io.IOException;

public interface CurrencyConvertInputDataBoundary {

  void execute(CurrencyConvertInputData inputData) throws IOException;

}
