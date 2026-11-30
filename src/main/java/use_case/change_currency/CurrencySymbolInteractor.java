package use_case.change_currency;

import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencySymbolInteractor implements CurrencySymbolInputBoundary {

  private final CurrencySymbolDataAccessInterface dataAccess;
  private final CurrencySymbolOutputBoundary presenter;

  public CurrencySymbolInteractor(CurrencySymbolDataAccessInterface dataAccess, CurrencySymbolOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(CurrencySymbolInputData inputData) throws IOException {

    String currencySymbol = dataAccess.getSymbol(inputData.getSource(), inputData.getCurrencyCode());
    String[] symbolList = dataAccess.getSymbolList(inputData.getSource());
    JSONArray symbolListJSON = dataAccess.getSymbolJSONList(inputData.getSource());
    ArrayList<String> symbolArray = dataAccess.getSymbolArray(inputData.getSource());

    if (!currencySymbol.equals("Symbol not Found!")) {
      CurrencySymbolOutputData outputData = new CurrencySymbolOutputData(currencySymbol, symbolList, symbolListJSON, symbolArray);
      this.presenter.prepareSuccessView(outputData);
    } else {
      this.presenter.prepareFailView("Unable to Retrieve Symbol!");
    }


  }
}
