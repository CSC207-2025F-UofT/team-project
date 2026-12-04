package interface_adapter.transactions;

import use_case.transactions.TransactionDashboardInputBoundary;
import use_case.transactions.TransactionDashboardInputData;
import entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Interface adapter for authenticated dashboard requests. */
public final class TransactionDashboardController {
    private final TransactionDashboardInputBoundary inputBoundary;
    public TransactionDashboardController(TransactionDashboardInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }
    public void loadAccounts(int id) { inputBoundary.execute(TransactionDashboardInputData.loadAccounts(id)); }
    public void loadAccount(int id, String selection) {
        inputBoundary.execute(TransactionDashboardInputData.loadAccount(id, selection));
    }
    public void addTransaction(int id, String selection, TransactionType type, BigDecimal amount,
            String description, LocalDate date, String currency) {
        inputBoundary.execute(TransactionDashboardInputData.add(id, selection, type, amount, description, date, currency));
    }
    public void deleteTransaction(int id, String selection, TransactionType type, int transactionId) {
        inputBoundary.execute(TransactionDashboardInputData.delete(id, selection, type, transactionId));
    }
}
