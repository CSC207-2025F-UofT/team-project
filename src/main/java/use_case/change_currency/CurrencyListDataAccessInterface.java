package use_case.change_currency;
import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;

public interface CurrencyListDataAccessInterface {

  public String[] getCurrencyList(String source) throws IOException;

  public JSONArray getCurrencyListJSON(String source) throws IOException;

  public ArrayList<String> getCurrencyArray(String source) throws IOException;
}
