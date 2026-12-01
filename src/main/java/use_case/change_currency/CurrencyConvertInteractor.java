package use_case.change_currency;

import java.io.IOException;

public class CurrencyConvertInteractor implements CurrencyConvertInputDataBoundary {

  private final CurrencyConvertDataAccessInterface dataAccess;
  private final CurrencyConvertOutputDataBoundary presenter;

  public CurrencyConvertInteractor(CurrencyConvertDataAccessInterface dataAccess, CurrencyConvertOutputDataBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(CurrencyConvertInputData inputData) throws IOException {
    CurrencyConvertOutputData outputData = new CurrencyConvertOutputData(dataAccess.getConvertedAmount(inputData.getBalance(), inputData.getDefaultCurrency(), inputData.getUpdatedCurrency(), inputData.getExchangeRate()));
    this.getPresenter().prepareSuccessView(outputData);
  }

  public CurrencyConvertDataAccessInterface getDataAccess() {
    return this.dataAccess;
  }

  public CurrencyConvertOutputDataBoundary getPresenter() {
    return this.presenter;
  }
}
