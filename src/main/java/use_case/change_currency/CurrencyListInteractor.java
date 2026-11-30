package use_case.change_currency;
import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencyListInteractor implements CurrencyListInputDataBoundary {

  private final CurrencyListDataAccessInterface dataAccess;
  private final CurrencyListOutputDataBoundary presenter;

  public CurrencyListInteractor(CurrencyListDataAccessInterface dataAccess, CurrencyListOutputDataBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(CurrencyListInputData inputData) throws IOException {
    CurrencyListInteractor thisData = new CurrencyListInteractor(this.dataAccess, this.presenter);
    ArrayList<String> currencyArray = thisData.getDataAccess().getCurrencyArray(inputData.getSource());
    String[] currencyList = thisData.getDataAccess().getCurrencyList(inputData.getSource());
    JSONArray currencyListJSON = thisData.getDataAccess().getCurrencyListJSON(inputData.getSource());

    if (currencyArray.size() != 0 && currencyList.length != 0 && currencyListJSON.length() != 0) {
      CurrencyListOutputData outputData = new CurrencyListOutputData(currencyList, currencyListJSON, currencyArray);
      thisData.getPresenter().prepareSuccessView(outputData);
    } else {
      thisData.getPresenter().prepareFailView("Unable to read currencies!");
    }}

  public CurrencyListDataAccessInterface getDataAccess() {
    CurrencyListInteractor thisData = new CurrencyListInteractor(this.dataAccess, this.presenter);
    return thisData.dataAccess;
    }

  public CurrencyListOutputDataBoundary getPresenter() {
    CurrencyListInteractor thisData = new CurrencyListInteractor(this.dataAccess, this.presenter);
    return thisData.presenter;
  }
  }

