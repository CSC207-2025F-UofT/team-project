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
        for (String code : catalog.keySet()) {
            symbolsByCode.put(code, catalog.getString(code));
        }
        if (symbolsByCode.isEmpty()) throw new IOException("The currency catalog is empty.");
    }

    @Override
    public String[] getCurrencyCodes() {
        return symbolsByCode.keySet().toArray(new String[0]);
    }

    @Override
    public String getSymbol(String currencyCode) {
        return symbolsByCode.getOrDefault(currencyCode, "Symbol not Found!");
    }

    @Override
    public String getAccountCurrency(String accountSelection) throws IOException {
        return findAccount(readProfiles(), accountSelection).getString("currency");
    }

    @Override
    public void updateAccountCurrency(String accountSelection, String currencyCode) throws IOException {
        if (!symbolsByCode.containsKey(currencyCode)) {
            throw new IllegalArgumentException("Unsupported currency: " + currencyCode);
        }
        JSONObject profiles = readProfiles();
        JSONObject account = findAccount(profiles, accountSelection);
        account.put("currency", currencyCode);
        Files.writeString(profilesPath, profiles.toString(2));
    }

    @Override
    public NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(
            String currencyCode, LocalDate startDate, LocalDate endDate) throws IOException {
        try {
            return BankOfCanadaDataAccess.getCadPerUnitForRange(currencyCode, startDate, endDate);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Exchange-rate lookup was interrupted.", exception);
        }
    }

    private JSONObject readProfiles() throws IOException {
        if (!Files.exists(profilesPath)) {
            throw new IOException("Missing profile database: " + profilesPath);
        }
        return new JSONObject(Files.readString(profilesPath));
    }

    /** Match the complete display label; account/profile names may contain an em dash. */
    private JSONObject findAccount(JSONObject data, String selection) throws IOException {
        if (selection == null || selection.isBlank()) {
            throw new IllegalArgumentException("Select an account first.");
        }
        JSONArray profiles = data.optJSONArray("profiles");
        if (profiles == null) throw new IOException("Profile database is missing its profiles list.");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject profile = profiles.getJSONObject(i);
            JSONArray accounts = profile.optJSONArray("accounts");
            if (accounts == null) continue;
            for (int j = 0; j < accounts.length(); j++) {
                JSONObject account = accounts.getJSONObject(j);
                String label = profile.getString("name") + " — " + account.getString("name");
                if (label.equals(selection)) return account;
            }
        }
        throw new IOException("Selected account could not be found: " + selection);
    }
}
