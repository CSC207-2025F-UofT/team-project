package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.CurrencyListDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;

/** Loads the currency catalog once and serves defensive copies to callers. */
public class CurrencyListDataAccess implements CurrencyListDataAccessInterface {
  private final String source;
  private final String[] currencyList;
  private final JSONArray currencyListJSON;
  private final ArrayList<String> currencyArray;

  public CurrencyListDataAccess(String source) throws IOException {
    this.source = Objects.requireNonNull(source, "Currency source is required.");
    String contents = Files.readString(Path.of(this.source));
    JSONObject currencyMapping = new JSONObject(contents);
    this.currencyListJSON = new JSONArray(currencyMapping.keySet());
    this.currencyList = new String[this.currencyListJSON.length()];
    this.currencyArray = new ArrayList<>();
    for (int i = 0; i < this.currencyListJSON.length(); i++) {
      String code = this.currencyListJSON.getString(i);
      this.currencyList[i] = code;
      this.currencyArray.add(code);
    }
  }

  @Override
  public String[] getCurrencyList(String source) {
    return currencyList.clone();
  }

  @Override
  public JSONArray getCurrencyListJSON(String source) {
    return new JSONArray(currencyListJSON.toString());
  }

  @Override
  public ArrayList<String> getCurrencyArray(String source) {
    return new ArrayList<>(currencyArray);
  }
}
