package use_case.transactions;

import entity.Transaction;
import entity.TransactionType;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/** Coordinates authenticated dashboard actions without knowing about Swing or JSON. */
public final class TransactionDashboardInteractor implements TransactionDashboardInputBoundary {
    private final TransactionDataAccessInterface dataAccess;
    private final TransactionDashboardOutputBoundary presenter;

    public TransactionDashboardInteractor(TransactionDataAccessInterface dataAccess,
            TransactionDashboardOutputBoundary presenter) {
        this.dataAccess = dataAccess; this.presenter = presenter;
    }

    @Override
    public void execute(TransactionDashboardInputData input) {
        try {
            int profileId = input.getUserProfileId();
            String account = input.getAccountSelection();
            switch (input.getAction()) {
                case LOAD_ACCOUNTS:
                    presenter.present(new TransactionDashboardOutputData(
                        dataAccess.getAccountNames(profileId), Collections.emptyList(),
                        Collections.emptyList(), BigDecimal.ZERO, BigDecimal.ZERO, null, ""));
                    break;
                case LOAD_ACCOUNT:
                    presentAccount(profileId, account, "");
                    break;
                case ADD_TRANSACTION:
                    Transaction transaction = new Transaction(0, input.getType(), input.getAmount(),
                        input.getDescription(), input.getDate(), input.getCurrency());
                    dataAccess.addTransaction(profileId, account, transaction);
                    presentAccount(profileId, account, "Transaction added successfully.");
                    break;
                case DELETE_TRANSACTION:
                    if (dataAccess.deleteTransaction(profileId, account, input.getType(), input.getTransactionId())) {
                        presentAccount(profileId, account, "Transaction deleted successfully.");
                    } else presenter.presentError("Transaction could not be found.");
                    break;
                default:
                    presenter.presentError("Unsupported dashboard action.");
            }
        } catch (IOException | IllegalArgumentException exception) {
            presenter.presentError(exception.getMessage());
        }
    }

    private void presentAccount(int profileId, String selection, String message) throws IOException {
        List<Transaction> income = dataAccess.getTransactions(profileId, selection, TransactionType.INCOME);
        List<Transaction> expenses = dataAccess.getTransactions(profileId, selection, TransactionType.EXPENSE);
        AccountSummaryData summary = dataAccess.getAccountSummary(profileId, selection);
        presenter.present(new TransactionDashboardOutputData(null, income, expenses,
            total(income), total(expenses), summary, message));
    }

    private BigDecimal total(List<Transaction> transactions) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction transaction : transactions) sum = sum.add(transaction.getAmount());
        return sum;
    }
}
