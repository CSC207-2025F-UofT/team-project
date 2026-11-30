package frameworks_and_drivers.currency;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.CurrencyListDataAccessInterface;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class CurrencyListDataAccess implements CurrencyListDataAccessInterface {
  private String source = "data/Currencies.json";
  private String[] currencyList;
  private JSONArray currencyListJSON;
  private ArrayList<String> currencyArray;

  public CurrencyListDataAccess (String source) throws IOException {
    this.source = source;
    String contents = Files.readString(Path.of(this.source));

    JSONObject currencyMapping = new JSONObject(contents);
    JSONArray currencyListJSON = new JSONArray(currencyMapping.keySet());

    this.currencyListJSON = currencyListJSON;
    String[] currencyList = new String[this.currencyListJSON.length()];
    for (int i = 0; i < this.currencyListJSON.length(); i++) {
       currencyList[i] = this.currencyListJSON.get(i).toString();
    }

    this.currencyList = currencyList;
    ArrayList<String> currencyArray = new ArrayList<>();
    for (int i = 0; i < this.currencyList.length; i++) {
      currencyArray.add(i, this.currencyList[i]);
    }
    this.currencyArray = currencyArray;
  }

  @Override
  public String[] getCurrencyList(String source) throws IOException {
    CurrencyListDataAccess thisData = new CurrencyListDataAccess(source);
    return thisData.currencyList;
  }

  @Override
  public JSONArray getCurrencyListJSON(String source) throws IOException {
    CurrencyListDataAccess thisData = new CurrencyListDataAccess(source);
    return thisData.currencyListJSON;
  }

  @Override
  public ArrayList<String> getCurrencyArray(String source) throws IOException {
    CurrencyListDataAccess thisData = new CurrencyListDataAccess(source);
    return thisData.currencyArray;
  }
}
