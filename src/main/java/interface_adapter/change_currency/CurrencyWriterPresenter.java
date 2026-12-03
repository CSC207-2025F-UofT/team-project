package interface_adapter.change_currency;

import use_case.change_currency.CurrencyWriterOutputData;
import use_case.change_currency.CurrencyWriterOutputDataBoundary;

public class CurrencyWriterPresenter implements CurrencyWriterOutputDataBoundary {

  private CurrencyWriterViewModel viewModel;

  public CurrencyWriterPresenter(CurrencyWriterViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CurrencyWriterOutputData outputData) {
    viewModel.setAccountID(outputData.getAccountID());
    viewModel.setProfileID(outputData.getProfileID());
    viewModel.setChangedCurrency(outputData.getChangedCurrency());
  }

  @Override
  public void prepareFailView(String error) {
    viewModel.setAccountID(0);
    viewModel.setProfileID(0);
    viewModel.setChangedCurrency("NaN");
  }
}
