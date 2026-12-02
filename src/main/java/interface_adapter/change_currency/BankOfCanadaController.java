package interface_adapter.change_currency;

import use_case.change_currency.BankOfCanadaInputData;
import use_case.change_currency.BankOfCanadaInputDataBoundary;

import java.io.IOException;
import java.time.LocalDate;

public class BankOfCanadaController {

  private final BankOfCanadaInputDataBoundary inputBoundary;

  public BankOfCanadaController(BankOfCanadaInputDataBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  public void execute(String currencyCode, LocalDate date) throws IOException, InterruptedException {
    BankOfCanadaInputData inputData = new BankOfCanadaInputData(date, currencyCode);
    inputBoundary.execute(inputData);
  }

}
