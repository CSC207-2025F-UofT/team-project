package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.CurrencySymbolDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class CurrencySymbolDataAccess implements CurrencySymbolDataAccessInterface {
  private String source = "data/Currencies.json";
  private String[] symbolList;
  private JSONArray symbolListJSON;
  private ArrayList<String> symbolArray;
  private CurrencyListDataAccess currencies;

  public CurrencySymbolDataAccess(String source) throws IOException {
    this.source = source;
    this.currencies = new CurrencyListDataAccess(source);
    String contents = Files.readString(Path.of(this.source));

    JSONObject symbolMapping = new JSONObject(contents);
    String[] currencyList = this.currencies.getCurrencyList(this.source);

    String[] symbolList = new String[currencyList.length];
    ArrayList<String> symbolArray = new ArrayList<>();
    JSONArray symbolListJSON = new JSONArray();

    for (int i = 0; i < currencyList.length; i++) {
      symbolList[i] = symbolMapping.get(currencyList[i]).toString();
      symbolArray.add(i, symbolMapping.get(currencyList[i]).toString());
      symbolListJSON.put(symbolMapping.get(currencyList[i]).toString());
    }

    this.symbolListJSON = symbolListJSON;
    this.symbolArray = symbolArray;
    this.symbolList = symbolList;
  }

  @Override
  public String[] getSymbolList(String source) throws IOException {
    CurrencySymbolDataAccess thisData = new CurrencySymbolDataAccess(source);
    return this.symbolList;
  }

  @Override
  public JSONArray getSymbolJSONList(String source) throws IOException {
    CurrencySymbolDataAccess thisData = new CurrencySymbolDataAccess(source);
    return this.symbolListJSON;
  }

  @Override
  public ArrayList<String> getSymbolArray(String source) throws IOException {
    CurrencySymbolDataAccess thisData = new CurrencySymbolDataAccess(source);
    return this.symbolArray;
  }

  @Override
  public CurrencyListDataAccess getCurrencies(String source) throws IOException {
    CurrencySymbolDataAccess thisData = new CurrencySymbolDataAccess(source);
    return this.currencies;
  }

  @Override
  public String getSymbol(String source, String currency) throws IOException {
    CurrencySymbolDataAccess thisData = new CurrencySymbolDataAccess(source);
    for (int i = 0; i < thisData.getSymbolList(source).length; i++) {
      if (thisData.getCurrencies(source).getCurrencyList(source)[i].equals(currency)) {
        return thisData.getSymbolList(source)[i];
      } else {
        i = i;
      }
    }
    return "Symbol not Found!";}
}
