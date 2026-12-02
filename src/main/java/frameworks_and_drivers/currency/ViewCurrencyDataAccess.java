package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.ViewCurrencyDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads an account's currency once; getters return the values already loaded. */
public class ViewCurrencyDataAccess implements ViewCurrencyDataAccessInterface {
  private final int profileID;
  private final int accountID;
  private final String defaultCurrency;

  public ViewCurrencyDataAccess(int profileID, int accountID) throws IOException {
    this.profileID = profileID;
    this.accountID = accountID;
    String foundCurrency = "NaN";
    String contents = Files.readString(Path.of("data/Profiles.json"));
    JSONObject savedData = new JSONObject(contents);
    JSONArray profiles = savedData.getJSONArray("profiles");

    for (int i = 0; i < profiles.length(); i++) {
      JSONObject profile = profiles.getJSONObject(i);
      if (profile.getInt("id") != profileID) continue;
      JSONArray accounts = profile.getJSONArray("accounts");
      for (int j = 0; j < accounts.length(); j++) {
        JSONObject account = accounts.getJSONObject(j);
        if (account.getInt("id") == accountID) {
          foundCurrency = account.getString("currency");
          break;
        }
      }
      break;
    }
    this.defaultCurrency = foundCurrency;
  }

  @Override
  public int getProfileID(int profileID, int accountID) {
    return this.profileID;
  }

  @Override
  public int getAccountID(int profileID, int accountID) {
    return this.accountID;
  }

  @Override
  public String getDefaultCurrency(int profileID, int accountID) {
    return defaultCurrency;
  }
}
