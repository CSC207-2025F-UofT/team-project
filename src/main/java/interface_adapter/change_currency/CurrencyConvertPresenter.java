package interface_adapter.change_currency;

import use_case.change_currency.CurrencyConvertOutputData;
import use_case.change_currency.CurrencyConvertOutputDataBoundary;

import java.io.IOException;

public class CurrencyConvertPresenter implements CurrencyConvertOutputDataBoundary {

  private CurrencyConvertViewModel viewModel;

  public CurrencyConvertPresenter(CurrencyConvertViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CurrencyConvertOutputData outputData) throws IOException {
    viewModel.setUpdatedBalance(outputData.getConvertedBalance());
  }

  @Override
  public void prepareFailView(CurrencyConvertOutputData outputData) throws IOException {
      prepareSuccessView(outputData);
  }
}
