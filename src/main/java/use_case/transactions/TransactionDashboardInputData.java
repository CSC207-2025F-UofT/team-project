package use_case.transactions;

import entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Request data for authenticated dashboard operations. */
public final class TransactionDashboardInputData {
    public enum Action { LOAD_ACCOUNTS, LOAD_ACCOUNT, ADD_TRANSACTION, DELETE_TRANSACTION }
    private final Action action;
    private final int userProfileId;
    private final String accountSelection;
    private final TransactionType type;
    private final BigDecimal amount;
    private final String description;
    private final LocalDate date;
    private final int transactionId;
    private final String currency;

    private TransactionDashboardInputData(Action action, int userProfileId, String accountSelection,
            TransactionType type, BigDecimal amount, String description, LocalDate date,
            int transactionId, String currency) {
        this.action = action; this.userProfileId = userProfileId; this.accountSelection = accountSelection;
        this.type = type; this.amount = amount; this.description = description; this.date = date;
        this.transactionId = transactionId; this.currency = currency;
    }
    public static TransactionDashboardInputData loadAccounts(int id) {
        return new TransactionDashboardInputData(Action.LOAD_ACCOUNTS, id, null, null, null, null, null, -1, null);
    }
    public static TransactionDashboardInputData loadAccount(int id, String selection) {
        return new TransactionDashboardInputData(Action.LOAD_ACCOUNT, id, selection, null, null, null, null, -1, null);
    }
    public static TransactionDashboardInputData add(int id, String selection, TransactionType type,
            BigDecimal amount, String description, LocalDate date, String currency) {
        return new TransactionDashboardInputData(Action.ADD_TRANSACTION, id, selection, type,
            amount, description, date, -1, currency);
    }
    public static TransactionDashboardInputData delete(int id, String selection, TransactionType type, int transactionId) {
        return new TransactionDashboardInputData(Action.DELETE_TRANSACTION, id, selection, type,
            null, null, null, transactionId, null);
    }
    public Action getAction() { return action; }
    public int getUserProfileId() { return userProfileId; }
    public String getAccountSelection() { return accountSelection; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public int getTransactionId() { return transactionId; }
    public String getCurrency() { return currency; }
}
