package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.ChangeCurrencyDataAccessInterface;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NavigableMap;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** JSON implementation of the currency use case's data-access boundary. */
public final class JsonCurrencyDataAccess implements ChangeCurrencyDataAccessInterface {
    private final Path profilesPath;
    private final Map<String, String> symbolsByCode = new LinkedHashMap<>();

    public JsonCurrencyDataAccess(Path profilesPath, Path currenciesPath) throws IOException {
        this.profilesPath = Objects.requireNonNull(profilesPath, "Profiles path is required.");
        Objects.requireNonNull(currenciesPath, "Currencies path is required.");
        JSONObject catalog = new JSONObject(Files.readString(currenciesPath));
        for (String code : catalog.keySet()) symbolsByCode.put(code, catalog.getString(code));
        if (symbolsByCode.isEmpty()) throw new IOException("The currency catalog is empty.");
    }
    @Override public String[] getCurrencyCodes() { return symbolsByCode.keySet().toArray(new String[0]); }
    @Override public String getSymbol(String code) { return symbolsByCode.getOrDefault(code, "Symbol not Found!"); }

    @Override
    public String getAccountCurrency(int userProfileId, String selection) throws IOException {
        return findAccount(readProfiles(), userProfileId, selection).getString("currency");
    }
    @Override
    public void updateAccountCurrency(int userProfileId, String selection, String code) throws IOException {
        if (!symbolsByCode.containsKey(code)) throw new IllegalArgumentException("Unsupported currency: " + code);
        JSONObject profiles = readProfiles();
        JSONObject account = findAccount(profiles, userProfileId, selection);
        account.put("currency", code);
        Files.writeString(profilesPath, profiles.toString(2));
    }
    @Override
    public NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(String code, LocalDate start, LocalDate end)
            throws IOException {
        try {
            return BankOfCanadaDataAccess.getCadPerUnitForRange(code, start, end);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Exchange-rate lookup was interrupted.", exception);
        }
    }
    private JSONObject readProfiles() throws IOException {
        if (!Files.exists(profilesPath)) throw new IOException("Missing profile database: " + profilesPath);
        return new JSONObject(Files.readString(profilesPath));
    }
    /** Match an account only inside the authenticated profile. */
    private JSONObject findAccount(JSONObject data, int userProfileId, String selection) throws IOException {
        if (selection == null || selection.isBlank()) throw new IllegalArgumentException("Select an account first.");
        JSONArray profiles = data.optJSONArray("profiles");
        if (profiles == null) throw new IOException("Profile database is missing its profiles list.");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject profile = profiles.getJSONObject(i);
            if (profile.getInt("id") != userProfileId) continue;
            if (profile.optString("passwordHash", "").isBlank()) {
                throw new IOException("This legacy profile has no login credentials.");
            }
            JSONArray accounts = profile.optJSONArray("accounts");
            if (accounts != null) {
                for (int j = 0; j < accounts.length(); j++) {
                    JSONObject account = accounts.getJSONObject(j);
                    String label = profile.getString("name") + " — " + account.getString("name");
                    if (label.equals(selection)) return account;
                }
            }
            break;
        }
        throw new IOException("Selected account does not belong to the authenticated profile.");
    }
}
