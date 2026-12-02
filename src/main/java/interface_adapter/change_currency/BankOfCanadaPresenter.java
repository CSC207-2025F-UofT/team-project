package interface_adapter.change_currency;

import use_case.change_currency.BankOfCanadaOutputData;
import use_case.change_currency.BankOfCanadaOutputDataBoundary;

import java.io.IOException;

public class BankOfCanadaPresenter implements BankOfCanadaOutputDataBoundary {

  private BankOfCanadaViewModel viewModel;

  public BankOfCanadaPresenter(BankOfCanadaViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(BankOfCanadaOutputData outputData) throws IOException {
    viewModel.setCurrencyCode(outputData.getCurrencyCode());
    viewModel.setDate((outputData.getDate()));
    viewModel.setExchangeRate(outputData.getExchangeRate());
  }

  @Override
  public void prepareFailView(BankOfCanadaOutputData outputData) throws IOException {
    this.prepareSuccessView(outputData);
  }
}
