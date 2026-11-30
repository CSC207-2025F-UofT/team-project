package interface_adapter.change_currency;

import use_case.change_currency.CurrencySymbolOutputBoundary;
import use_case.change_currency.CurrencySymbolOutputData;

import java.io.IOException;

public class CurrencySymbolPresenter implements CurrencySymbolOutputBoundary {

  private CurrencySymbolViewModel viewModel;

  public CurrencySymbolPresenter(CurrencySymbolViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CurrencySymbolOutputData outputData) throws IOException {
    viewModel.setDefaultSymbol(outputData.getCurrencySymbol());
  }

  @Override
  public void prepareFailView(String error) {
    viewModel.setDefaultSymbol("#");
  }
}
