package use_case.change_currency;

import java.io.IOException;

public interface CurrencyListInputDataBoundary {

  void execute(CurrencyListInputData inputData) throws IOException;

}


