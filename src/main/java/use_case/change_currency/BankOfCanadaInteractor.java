package use_case.change_currency;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BankOfCanadaInteractor implements BankOfCanadaInputDataBoundary {

  private final BankOfCanadaDataAccessInterface dataAccess;
  private final BankOfCanadaOutputDataBoundary presenter;

  public BankOfCanadaInteractor(BankOfCanadaDataAccessInterface dataAccess, BankOfCanadaOutputDataBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(BankOfCanadaInputData inputData) throws IOException, InterruptedException {
    String currencyCode = this.dataAccess.getCurrencyCode(inputData.getCurrencyCode(), inputData.getDate());
    LocalDate date = this.dataAccess.getDate(inputData.getCurrencyCode(), inputData.getDate());
    BigDecimal exchangeRate = this.dataAccess.getCadPerUnit(inputData.getCurrencyCode(), inputData.getDate());

    BankOfCanadaOutputData outputData = new BankOfCanadaOutputData(currencyCode, date, exchangeRate);
    this.presenter.prepareSuccessView(outputData);
  }

  public BankOfCanadaDataAccessInterface getDataAccess() {
    return this.dataAccess;
  }

  public BankOfCanadaOutputDataBoundary getPresenter() {
    return this.presenter;
  }
}
