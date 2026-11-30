package interface_adapter.change_currency;

import frameworks_and_drivers.currency.CurrencyListDataAccess;
import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;

public class CurrencyListViewModel {
  private String[] currencyList;
  private JSONArray currencyListJSON;
  private ArrayList<String> currencyArray;

  public CurrencyListViewModel(String[] currencyList, JSONArray currencyListJSON, ArrayList<String> currencyArray) {
    this.currencyList = currencyList;
    this.currencyListJSON = currencyListJSON;
    this.currencyArray = currencyArray;
  }

  public String[] getCurrencyList(String source) throws IOException {
    return this.currencyList;
  }

  public JSONArray getCurrencyListJSON(String source) throws IOException {
    return this.currencyListJSON;
  }

  public ArrayList<String> getCurrencyArray(String source) throws IOException {
    return this.currencyArray;
  }

  public boolean isSuccessful() {
    int list_one = this.currencyList.length;
    int list_two = this.currencyListJSON.length();
    int list_three = this.currencyArray.size();

    if (list_one != 0 && list_two != 0 && list_three != 0) {
      return true;
    } else {
      return false;
    }
  }

  public void setCurrencyList(String[] currencyList) {
    this.currencyList = currencyList;
  }

  public void setCurrencyListJSON(JSONArray currencyListJSON){
    this.currencyListJSON = currencyListJSON;
  }

  public void setCurrencyArray(ArrayList<String> currencyArray ) {
    this.currencyArray = currencyArray;
  }
}
