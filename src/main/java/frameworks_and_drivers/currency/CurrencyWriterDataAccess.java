package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.CurrencyWriterDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CurrencyWriterDataAccess implements CurrencyWriterDataAccessInterface {
  private int profileID;
  private int accountID;
  private String source = "data/Profiles.json";
  private String changedCurrency;

  public CurrencyWriterDataAccess(int profileID, int accountID, String source, String changedCurrency) {
    this.profileID = profileID;
    this.accountID = accountID;
    this.source = source;
    this.changedCurrency = changedCurrency;
  }

  @Override
  public String writeNewCurrency(int profileID, int accountID, String source, String changedCurrency) throws IOException {
    String contents = Files.readString(Path.of(source));
    JSONObject allProfiles = new JSONObject(contents);

    JSONArray profiles = allProfiles.getJSONArray("profiles");
    for (int i = 0; i < profiles.length(); i++) {
      if (profiles.getJSONObject(i).getInt("id") == profileID) {
        JSONArray accounts = profiles.getJSONObject(i).getJSONArray("accounts");
        for (int j = 0; j < accounts.length(); j++) {
          if (accounts.getJSONObject(j).getInt("id") == accountID) {
            JSONObject account = accounts.getJSONObject(j);
            account.put("currency", changedCurrency);
            Files.writeString(Path.of(source), allProfiles.toString(4));
            return "Success";
          } else {
            j = j;
          }
        }
      } else {
        i = i;
      }
    }
  return "Failure";}

  @Override
  public int getProfileID(int profileID, int accountID, String source, String changedCurrency) {
    CurrencyWriterDataAccess thisData = new CurrencyWriterDataAccess(profileID, accountID, source, changedCurrency);
    return thisData.profileID;
  }

  @Override
  public int getAccountID(int profileID, int accountID, String source, String changedCurrency) {
    CurrencyWriterDataAccess thisData = new CurrencyWriterDataAccess(profileID, accountID, source, changedCurrency);
    return thisData.accountID;
  }

  @Override
  public String getChangedCurrency(int profileID, int accountID, String source, String changedCurrency) {
    CurrencyWriterDataAccess thisData = new CurrencyWriterDataAccess(profileID, accountID, source, changedCurrency);
    return thisData.changedCurrency;
  }

  @Override
  public String getSource(int profileID, int accountID, String source, String changedCurrency) {
    CurrencyWriterDataAccess thisData = new CurrencyWriterDataAccess(profileID, accountID, source, changedCurrency);
    return thisData.source;
  }
}
