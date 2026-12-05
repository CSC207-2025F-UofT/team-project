package frameworks_and_drivers.persistence;

import use_case.create_account.AccountDataAccessInterface;
import entity.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/** JSON gateway for accounts stored in the shared Profiles.json database. */
public final class JsonAccountDataAccess implements AccountDataAccessInterface {
    private final Path filePath;
    public JsonAccountDataAccess(Path filePath) { this.filePath = filePath; }

    private JSONObject read() {
        try { return new JSONObject(Files.readString(filePath)); }
        catch (IOException e) { throw new IllegalStateException("Unable to read profile data.", e); }
    }

    private void write(JSONObject data) {
        try {
            if (filePath.getParent() != null) Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, data.toString(2));
        } catch (IOException e) { throw new IllegalStateException("Unable to save profile data.", e); }
    }

    @Override
    public UserProfile getUserProfile(int id) {
        JSONArray profiles = read().getJSONArray("profiles");
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject row = profiles.getJSONObject(i);
            if (row.getInt("id") == id) {
                LocalDateTime created = LocalDateTime.parse(row.optString("createdAt", LocalDateTime.now().toString()));
                String email = row.optString("email", "");
                String passwordHash = row.optString("passwordHash", "");
                UserProfile profile = passwordHash.isBlank()
                    ? new UserProfile(id, row.getString("name"), created)
                    : new UserProfile(id, row.getString("name"), passwordHash, created);
                JSONArray accounts = row.optJSONArray("accounts");
                if (accounts != null)
                    for (int j = 0; j < accounts.length(); j++) profile.addAccount(readAccount(accounts.getJSONObject(j), id));
                return profile;
            }
        }
        return null;
    }

    private Account readAccount(JSONObject row, int ownerId) {
        int id = row.getInt("id");
        String name = row.getString("name");
        BigDecimal balance = new BigDecimal(row.getString("balance"));
        String currency = row.getString("currency");
        LocalDateTime created = LocalDateTime.parse(row.getString("createdAt"));
        switch (AccountType.valueOf(row.getString("type"))) {
            case SAVINGS:
                return new SavingsAccount(id, ownerId, name, balance, currency,
                    new BigDecimal(row.optString("annualInterestRate", "0")), created);
            case CHEQUING:
                return new ChequingAccount(id, ownerId, name, balance, currency,
                    new BigDecimal(row.optString("overdraftLimit", "0")), created);
            case CASH:
                return new CashAccount(id, ownerId, name, balance, currency,
                    row.optString("storageLocation", "Wallet"), created);
            default: throw new IllegalArgumentException("Unknown account type.");
        }
    }

    @Override
    public boolean accountNameExists(int userId, String name) {
        UserProfile profile = getUserProfile(userId);
        return profile != null && profile.getAccounts().stream()
            .anyMatch(a -> a.getAccountName().equalsIgnoreCase(name.trim()));
    }

    @Override public int nextAccountId() { return read().optInt("nextAccountId", 1); }

    @Override
    public void saveAccount(Account account, UserProfile updatedProfile) {
        if (account == null || updatedProfile == null) {
            throw new IllegalArgumentException("Account and owning profile are required.");
        }
        if (account.getOwnerProfileId() != updatedProfile.getId()) {
            throw new IllegalArgumentException("The account does not belong to this profile.");
        }
        if (updatedProfile.getAccounts().stream()
                .noneMatch(existing -> existing.getAccountID() == account.getAccountID())) {
            throw new IllegalArgumentException("The new account must be attached to its owning profile.");
        }
        JSONObject data = read();
        JSONArray profiles = data.getJSONArray("profiles");
        boolean found = false;
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject profile = profiles.getJSONObject(i);
            if (profile.getInt("id") == updatedProfile.getId()) {
                JSONArray oldAccounts = profile.optJSONArray("accounts");
                if (oldAccounts != null) {
                    for (int j = 0; j < oldAccounts.length(); j++) {
                        JSONObject old = oldAccounts.getJSONObject(j);
                        if (old.getInt("id") != account.getAccountID()
                                && old.optString("name").equalsIgnoreCase(account.getAccountName())) {
                            throw new IllegalArgumentException("You already have an account with that name.");
                        }
                    }
                }
                JSONArray accounts = new JSONArray();
                for (Account a : updatedProfile.getAccounts()) {
                    JSONObject row = new JSONObject()
                        .put("id", a.getAccountID()).put("name", a.getAccountName())
                        .put("type", a.getAccountType().name()).put("balance", a.getBalance().toPlainString())
                        .put("currency", a.getCurrency()).put("createdAt", a.getCreatedAt().toString());
                    if (a instanceof SavingsAccount) row.put("annualInterestRate", ((SavingsAccount) a).getAnnualInterestRate().toPlainString());
                    if (a instanceof ChequingAccount) row.put("overdraftLimit", ((ChequingAccount) a).getOverdraftLimit().toPlainString());
                    if (a instanceof CashAccount) row.put("storageLocation", ((CashAccount) a).getStorageLocation());
                    // Account creation must not erase transaction history stored on an account.
                    if (oldAccounts != null) {
                        for (int j = 0; j < oldAccounts.length(); j++) {
                            JSONObject old = oldAccounts.getJSONObject(j);
                            if (old.getInt("id") == a.getAccountID()) {
                                if (old.has("income")) row.put("income", old.getJSONArray("income"));
                                if (old.has("expenses")) row.put("expenses", old.getJSONArray("expenses"));
                                break;
                            }
                        }
                    }
                    accounts.put(row);
                }
                profile.put("accounts", accounts);
                found = true;
                break;
            }
        }
        if (!found) throw new IllegalArgumentException("User profile could not be found.");
        data.put("nextAccountId", Math.max(data.optInt("nextAccountId", 1), account.getAccountID() + 1));
        write(data);
    }
}
