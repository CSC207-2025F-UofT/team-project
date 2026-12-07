package use_case.transactions;

import entity.Transaction;
import entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionDashboardInteractorTest {
    private FakeTransactionDataAccess dataAccess;
    private RecordingPresenter presenter;
    private TransactionDashboardInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeTransactionDataAccess();
        presenter = new RecordingPresenter();
        interactor = new TransactionDashboardInteractor(dataAccess, presenter);
    }

    @Test
    void loadAccountsPresentsAccountsForRequestedProfile() {
        dataAccess.accountNames = Arrays.asList("Cash", "Chequing");

        interactor.execute(TransactionDashboardInputData.loadAccounts(12));

        assertEquals(12, dataAccess.lastProfileId);
        assertEquals(Arrays.asList("Cash", "Chequing"), presenter.output.getAccounts());
        assertTrue(presenter.output.getIncome().isEmpty());
        assertTrue(presenter.errors.isEmpty());
    }

    @Test
    void loadAccountPresentsTransactionsAndTotals() {
        dataAccess.income = Arrays.asList(
                transaction(1, TransactionType.INCOME, "100.00"),
                transaction(2, TransactionType.INCOME, "25.50"));
        dataAccess.expenses = Collections.singletonList(
                transaction(3, TransactionType.EXPENSE, "40.25"));
        dataAccess.summary = new AccountSummaryData(
                entity.AccountType.CHEQUING, new BigDecimal("85.25"), "CAD", null);

        interactor.execute(TransactionDashboardInputData.loadAccount(7, "Chequing"));

        assertEquals("Chequing", dataAccess.lastAccount);
        assertEquals(new BigDecimal("125.50"), presenter.output.getTotalIncome());
        assertEquals(new BigDecimal("40.25"), presenter.output.getTotalExpenses());
        assertEquals(new BigDecimal("85.25"), presenter.output.getBalance());
        assertEquals(2, presenter.output.getIncome().size());
        assertEquals(1, presenter.output.getExpenses().size());
        assertTrue(presenter.errors.isEmpty());
    }

    @Test
    void addTransactionCreatesTransactionAndRefreshesAccount() {
        interactor.execute(TransactionDashboardInputData.add(
                4, "Cash", TransactionType.EXPENSE, new BigDecimal("12.50"),
                "Lunch", LocalDate.of(2026, 12, 1), "CAD"));

        assertEquals(4, dataAccess.lastProfileId);
        assertEquals("Cash", dataAccess.lastAccount);
        assertNotNull(dataAccess.addedTransaction);
        assertEquals(TransactionType.EXPENSE, dataAccess.addedTransaction.getType());
        assertEquals(new BigDecimal("12.50"), dataAccess.addedTransaction.getAmount());
        assertEquals("Lunch", dataAccess.addedTransaction.getDescription());
        assertEquals("CAD", dataAccess.addedTransaction.getCurrency());
        assertEquals("Transaction added successfully.", presenter.output.getMessage());
        assertTrue(presenter.errors.isEmpty());
    }

    @Test
    void deleteTransactionRefreshesAccountWhenFound() {
        dataAccess.deleteResult = true;

        interactor.execute(TransactionDashboardInputData.delete(
                9, "Savings", TransactionType.INCOME, 31));

        assertEquals(31, dataAccess.deletedTransactionId);
        assertEquals(TransactionType.INCOME, dataAccess.deletedType);
        assertEquals("Transaction deleted successfully.", presenter.output.getMessage());
        assertTrue(presenter.errors.isEmpty());
    }

    @Test
    void deleteTransactionPresentsErrorWhenNotFound() {
        dataAccess.deleteResult = false;

        interactor.execute(TransactionDashboardInputData.delete(
                9, "Savings", TransactionType.INCOME, 31));

        assertEquals(Collections.singletonList("Transaction could not be found."), presenter.errors);
        assertNull(presenter.output);
    }

    @Test
    void dataAccessIOExceptionIsPresentedAsError() {
        dataAccess.failOnRead = true;

        interactor.execute(TransactionDashboardInputData.loadAccount(2, "Cash"));

        assertEquals(Collections.singletonList("test read failure"), presenter.errors);
        assertNull(presenter.output);
    }

    private Transaction transaction(int id, TransactionType type, String amount) {
        return new Transaction(id, type, new BigDecimal(amount), "Test", LocalDate.of(2026, 12, 1), "CAD");
    }

    private static class RecordingPresenter implements TransactionDashboardOutputBoundary {
        private TransactionDashboardOutputData output;
        private final List<String> errors = new ArrayList<>();

        @Override
        public void present(TransactionDashboardOutputData outputData) {
            output = outputData;
        }

        @Override
        public void presentError(String message) {
            errors.add(message);
        }
    }

    private static class FakeTransactionDataAccess implements TransactionDataAccessInterface {
        private List<String> accountNames = Collections.emptyList();
        private List<Transaction> income = Collections.emptyList();
        private List<Transaction> expenses = Collections.emptyList();
        private AccountSummaryData summary =
                new AccountSummaryData(entity.AccountType.CASH, BigDecimal.ZERO, "CAD", null);
        private int lastProfileId = -1;
        private String lastAccount;
        private Transaction addedTransaction;
        private int deletedTransactionId = -1;
        private TransactionType deletedType;
        private boolean deleteResult;
        private boolean failOnRead;

        @Override
        public List<String> getAccountNames(int profileId) {
            lastProfileId = profileId;
            return accountNames;
        }

        @Override
        public AccountSummaryData getAccountSummary(int profileId, String account) throws IOException {
            checkReadFailure();
            lastProfileId = profileId;
            lastAccount = account;
            return summary;
        }

        @Override
        public List<Transaction> getTransactions(int profileId, String account, TransactionType type)
                throws IOException {
            checkReadFailure();
            lastProfileId = profileId;
            lastAccount = account;
            return type == TransactionType.INCOME ? income : expenses;
        }

        @Override
        public void addTransaction(int profileId, String account, Transaction transaction) {
            lastProfileId = profileId;
            lastAccount = account;
            addedTransaction = transaction;
        }

        @Override
        public boolean deleteTransaction(int profileId, String account, TransactionType type, int transactionId) {
            lastProfileId = profileId;
            lastAccount = account;
            deletedType = type;
            deletedTransactionId = transactionId;
            return deleteResult;
        }

        private void checkReadFailure() throws IOException {
            if (failOnRead) {
                throw new IOException("test read failure");
            }
        }
    }
}
