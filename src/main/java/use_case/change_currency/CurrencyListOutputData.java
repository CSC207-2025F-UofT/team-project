package use_case.change_currency;
import org.json.JSONArray;
import java.util.ArrayList;

public class CurrencyListOutputData {
  private String[] currencyList;
  private JSONArray currencyListJSON;
  private ArrayList<String> currencyArray;

  public CurrencyListOutputData(String[] currencyList, JSONArray currencyListJSON, ArrayList<String> currencyArray) {
    this.currencyList = currencyList;
    this.currencyListJSON = currencyListJSON;
    this.currencyArray = currencyArray;
  }

  public String[] getCurrencyList() {
    CurrencyListOutputData thisData = new CurrencyListOutputData(this.currencyList, this.currencyListJSON, this.currencyArray);
    return thisData.currencyList;
  }

  public JSONArray getCurrencyListJSON() {
    CurrencyListOutputData thisData = new CurrencyListOutputData(this.currencyList, this.currencyListJSON, this.currencyArray);
    return thisData.currencyListJSON;
  }

  public ArrayList<String> getCurrencyArray() {
    CurrencyListOutputData thisData = new CurrencyListOutputData(this.currencyList, this.currencyListJSON, this.currencyArray);
    return thisData.currencyArray;

  }
}
