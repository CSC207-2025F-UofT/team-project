package use_case.transactions;

import entity.Transaction;
import entity.TransactionType;
import java.io.IOException;
import java.util.List;

/** Data Access Interface owned by the use-case layer. All operations are profile-scoped. */
public interface TransactionDataAccessInterface {
    List<String> getAccountNames(int userProfileId) throws IOException;
    AccountSummaryData getAccountSummary(int userProfileId, String accountSelection) throws IOException;
    List<Transaction> getTransactions(int userProfileId, String accountSelection,
                                     TransactionType type) throws IOException;
    void addTransaction(int userProfileId, String accountSelection, Transaction transaction) throws IOException;
    boolean deleteTransaction(int userProfileId, String accountSelection,
                              TransactionType type, int transactionId) throws IOException;
}
