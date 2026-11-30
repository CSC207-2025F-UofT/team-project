package use_case.change_currency;

import java.io.IOException;

public interface BankOfCanadaInputDataBoundary {

  void execute(BankOfCanadaInputData inputData) throws IOException, InterruptedException;

}
