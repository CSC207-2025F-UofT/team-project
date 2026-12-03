package interface_adapter.change_currency;

import use_case.change_currency.CurrencyCalculatorOutputData;
import use_case.change_currency.CurrencyCalculatorOutputDataBoundary;

import java.io.IOException;

public class CurrencyCalculatorPresenter implements CurrencyCalculatorOutputDataBoundary {


  private CurrencyCalculatorViewModel viewModel;

  public CurrencyCalculatorPresenter(CurrencyCalculatorViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CurrencyCalculatorOutputData outputData) throws IOException {
    viewModel.setBalanceList(outputData.getBalanceList());
    viewModel.setTotalBalance(outputData.getTotalBalance());

  }

  @Override
  public void prepareFailView(CurrencyCalculatorOutputData outputData) throws IOException {
    this.prepareSuccessView(outputData);
  }
}
