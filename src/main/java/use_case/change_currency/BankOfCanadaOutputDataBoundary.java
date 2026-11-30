package use_case.change_currency;

import java.io.IOException;

public interface BankOfCanadaOutputDataBoundary {
  void prepareSuccessView(BankOfCanadaOutputData outputData) throws IOException;
  void prepareFailView(BankOfCanadaOutputData outputData) throws IOException;
}
