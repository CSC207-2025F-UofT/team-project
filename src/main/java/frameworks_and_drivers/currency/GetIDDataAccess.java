package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.GetIDDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Resolves the selected profile/account label once, then serves the cached IDs. */
public class GetIDDataAccess implements GetIDDataAccessInterface {
  private final int profileID;
  private final int accountID;

  public GetIDDataAccess(String profileAccountName) throws IOException {
    if (profileAccountName == null) {
      throw new IllegalArgumentException("A profile/account selection is required.");
    }
    String[] parts = profileAccountName.trim().split("—", 2);
    if (parts.length != 2) {
      throw new IllegalArgumentException("Expected a selection in 'Profile — Account' format.");
    }
    String profileName = parts[0].trim();
    String accountName = parts[1].trim();
    String contents = Files.readString(Path.of("data/Profiles.json"));
    JSONObject savedData = new JSONObject(contents);
    JSONArray profiles = savedData.getJSONArray("profiles");

    int foundProfileId = 0;
    int foundAccountId = 0;
    for (int i = 0; i < profiles.length(); i++) {
      JSONObject profile = profiles.getJSONObject(i);
      if (!profileName.equals(profile.optString("name"))) continue;
      foundProfileId = profile.getInt("id");
      JSONArray accounts = profile.getJSONArray("accounts");
      for (int j = 0; j < accounts.length(); j++) {
        JSONObject account = accounts.getJSONObject(j);
        if (accountName.equals(account.optString("name"))) {
          foundAccountId = account.getInt("id");
          break;
        }
      }
      break;
    }
    this.profileID = foundProfileId;
    this.accountID = foundAccountId;
  }

  @Override
  public int getProfileID(String profileAccount) {
    return profileID;
  }

  @Override
  public int getAccountID(String profileAccount) {
    return accountID;
  }
}
