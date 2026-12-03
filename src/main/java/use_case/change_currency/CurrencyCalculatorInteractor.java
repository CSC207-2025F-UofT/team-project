package use_case.change_currency;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencyCalculatorInteractor implements CurrencyCalculatorInputDataBoundary {

  private final CurrencyCalculatorDataAccessInterface dataAccess;
  private final CurrencyCalculatorOutputDataBoundary presenter;

  public CurrencyCalculatorInteractor(CurrencyCalculatorDataAccessInterface dataAccess, CurrencyCalculatorOutputDataBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }


  @Override
  public void execute(CurrencyCalculatorInputData inputData) throws IOException {
    float totalBalance = dataAccess.getTotalBalance();
    ArrayList<Float> listBalance = dataAccess.getBalanceList();

    CurrencyCalculatorOutputData outputData = new CurrencyCalculatorOutputData(totalBalance, listBalance);
    this.getPresenter().prepareSuccessView(outputData);
  }

  public CurrencyCalculatorDataAccessInterface getDataAccess() {return this.dataAccess;}

  public CurrencyCalculatorOutputDataBoundary getPresenter() {return presenter;}
}
