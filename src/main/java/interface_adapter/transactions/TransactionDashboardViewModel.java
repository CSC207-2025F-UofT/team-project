package interface_adapter.transactions;

import entity.Transaction;
import use_case.transactions.AccountSummaryData;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Display state shared with the Swing dashboard. */
public final class TransactionDashboardViewModel {
    private List<String> accounts = new ArrayList<>();
    private List<Transaction> income = new ArrayList<>();
    private List<Transaction> expenses = new ArrayList<>();
    private BigDecimal totalIncome = BigDecimal.ZERO;
    private BigDecimal totalExpenses = BigDecimal.ZERO;
    private AccountSummaryData accountSummary;
    private String message = "";
    private boolean error;

    public List<String> getAccounts() { return accounts; }
    public List<Transaction> getIncome() { return income; }
    public List<Transaction> getExpenses() { return expenses; }
    public BigDecimal getTotalIncome() { return totalIncome; }
    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public BigDecimal getBalance() { return accountSummary == null
        ? totalIncome.subtract(totalExpenses) : accountSummary.getBalance(); }
    public AccountSummaryData getAccountSummary() { return accountSummary; }
    public String getMessage() { return message; }
    public boolean isError() { return error; }

    void setAccounts(List<String> value) { accounts = new ArrayList<>(value); }
    void setIncome(List<Transaction> value) { income = new ArrayList<>(value); }
    void setExpenses(List<Transaction> value) { expenses = new ArrayList<>(value); }
    void setTotals(BigDecimal incomeTotal, BigDecimal expenseTotal) {
        totalIncome = incomeTotal; totalExpenses = expenseTotal;
    }
    void setAccountSummary(AccountSummaryData value) { accountSummary = value; }
    void setMessage(String value) { message = value; }
    void setError(boolean value) { error = value; }
}
