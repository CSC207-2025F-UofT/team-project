package interface_adapter.change_currency;

import org.json.JSONArray;
import use_case.change_currency.CurrencyListOutputData;
import use_case.change_currency.CurrencyListOutputDataBoundary;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencyListPresenter implements CurrencyListOutputDataBoundary {
  private CurrencyListViewModel viewModel;

  public CurrencyListPresenter(CurrencyListViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CurrencyListOutputData outputData) throws IOException {
    viewModel.setCurrencyArray(outputData.getCurrencyArray());
    viewModel.setCurrencyList(outputData.getCurrencyList());
    viewModel.setCurrencyListJSON(outputData.getCurrencyListJSON());
  }

  @Override
  public void prepareFailView(String error) {

    String[] defaultCurrencyList = new String[0];
    JSONArray defaultCurrencyJSON = new JSONArray();
    ArrayList<String> defaultCurrencyArray = new ArrayList<>();

    viewModel.setCurrencyArray(defaultCurrencyArray);
    viewModel.setCurrencyList(defaultCurrencyList);
    viewModel.setCurrencyListJSON(defaultCurrencyJSON);
  }
}
