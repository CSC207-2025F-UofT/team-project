package use_case.transactions;

import entity.Transaction;
import java.math.BigDecimal;
import java.util.List;

public final class TransactionDashboardOutputData {
    private final List<String> accounts;
    private final List<Transaction> income;
    private final List<Transaction> expenses;
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpenses;
    private final AccountSummaryData accountSummary;
    private final String message;

    public TransactionDashboardOutputData(List<String> accounts, List<Transaction> income,
            List<Transaction> expenses, BigDecimal totalIncome, BigDecimal totalExpenses,
            AccountSummaryData accountSummary, String message) {
        this.accounts = accounts; this.income = income; this.expenses = expenses;
        this.totalIncome = totalIncome; this.totalExpenses = totalExpenses;
        this.accountSummary = accountSummary; this.message = message;
    }
    public List<String> getAccounts() { return accounts; }
    public List<Transaction> getIncome() { return income; }
    public List<Transaction> getExpenses() { return expenses; }
    public BigDecimal getTotalIncome() { return totalIncome; }
    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public BigDecimal getBalance() { return accountSummary == null
        ? totalIncome.subtract(totalExpenses) : accountSummary.getBalance(); }
    public AccountSummaryData getAccountSummary() { return accountSummary; }
    public String getMessage() { return message; }
}
