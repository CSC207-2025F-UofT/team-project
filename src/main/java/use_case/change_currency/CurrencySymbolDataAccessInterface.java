package use_case.change_currency;
import frameworks_and_drivers.currency.CurrencyListDataAccess;
import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;

public interface CurrencySymbolDataAccessInterface {

   public String[] getSymbolList(String source) throws IOException;
   public JSONArray getSymbolJSONList(String source) throws IOException;
   public ArrayList<String> getSymbolArray(String source) throws IOException;
   public CurrencyListDataAccess getCurrencies(String source) throws IOException;
   public String getSymbol(String source, String currency) throws IOException;
}
