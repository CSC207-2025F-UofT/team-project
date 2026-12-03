package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.CurrencySymbolDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Loads currency symbols once; lookup operations never reread the JSON file. */
public class CurrencySymbolDataAccess implements CurrencySymbolDataAccessInterface {
  private final String source;
  private final String[] symbolList;
  private final JSONArray symbolListJSON;
  private final ArrayList<String> symbolArray;
  private final String[] currencyList;
  private final Map<String, String> symbolsByCode = new LinkedHashMap<>();

  public CurrencySymbolDataAccess(String source) throws IOException {
    this.source = source;
    String contents = Files.readString(Path.of(this.source));
    JSONObject symbolMapping = new JSONObject(contents);
    this.currencyList = symbolMapping.keySet().toArray(new String[0]);
    this.symbolList = new String[currencyList.length];
    this.symbolListJSON = new JSONArray();
    this.symbolArray = new ArrayList<>();

    for (int i = 0; i < currencyList.length; i++) {
      String code = currencyList[i];
      String symbol = symbolMapping.getString(code);
      symbolsByCode.put(code, symbol);
      symbolList[i] = symbol;
      symbolListJSON.put(symbol);
      symbolArray.add(symbol);
    }
  }

  @Override
  public String[] getSymbolList(String source) {
    return symbolList.clone();
  }

  @Override
  public JSONArray getSymbolJSONList(String source) {
    return new JSONArray(symbolListJSON.toString());
  }

  @Override
  public ArrayList<String> getSymbolArray(String source) {
    return new ArrayList<>(symbolArray);
  }

  @Override
  public CurrencyListDataAccess getCurrencies(String source) throws IOException {
    // Retained for compatibility with the original use-case interface.
    return new CurrencyListDataAccess(this.source);
  }

  @Override
  public String getSymbol(String source, String currency) {
    return symbolsByCode.getOrDefault(currency, "Symbol not Found!");
  }
}
