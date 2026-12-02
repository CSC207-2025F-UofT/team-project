package use_case.change_currency;

import org.json.JSONArray;

import java.util.ArrayList;

public class CurrencySymbolOutputData {

  private String currencySymbol;
  private String[] symbolList;
  private JSONArray symbolListJSON;
  private ArrayList<String> symbolArray;

  public CurrencySymbolOutputData(String currencySymbol, String[] symbolList, JSONArray symbolListJSON, ArrayList<String> symbolArray) {
    this.currencySymbol = currencySymbol;
    this.symbolList = symbolList;
    this.symbolListJSON = symbolListJSON;
    this.symbolArray = symbolArray;
  }

  public String getCurrencySymbol() {
    return this.currencySymbol;
  }

  public String[] getSymbolList() {
    return this.symbolList;
  }

  public JSONArray getSymbolListJSON() {
    return this.symbolListJSON;
  }

  public ArrayList<String> getSymbolArray() {
    return this.symbolArray;
  }
}
