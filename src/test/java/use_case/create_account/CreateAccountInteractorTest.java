package use_case.create_account;

import entity.Account;
import entity.AccountType;
import entity.CashAccount;
import entity.ChequingAccount;
import entity.SavingsAccount;
import entity.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CreateAccountInteractorTest {
    private FakeAccountDataAccess dataAccess;
    private RecordingPresenter presenter;
    private CreateAccountInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakeAccountDataAccess();
        presenter = new RecordingPresenter();
        interactor = new CreateAccountInteractor(dataAccess, presenter);
    }

    @Test
    void createsCashAccountAndPersistsIt() {
        interactor.execute(input("Wallet", AccountType.CASH, null));

        assertNotNull(presenter.success);
        assertNull(presenter.failure);
        assertEquals("Wallet", presenter.success.getAccountName());
        assertEquals(1, presenter.success.getAccountId());
        assertInstanceOf(CashAccount.class, dataAccess.savedAccount);
        assertEquals(BigDecimal.ZERO, dataAccess.savedAccount.getBalance());
        assertSame(dataAccess.profile, dataAccess.savedProfile);
        assertEquals(1, dataAccess.profile.getAccounts().size());
    }

    @Test
    void createsChequingAccount() {
        interactor.execute(input("Daily", AccountType.CHEQUING, null));

        assertInstanceOf(ChequingAccount.class, dataAccess.savedAccount);
        assertEquals(AccountType.CHEQUING, dataAccess.savedAccount.getAccountType());
    }

    @Test
    void createsSavingsAccountWithInterestRate() {
        interactor.execute(input("Emergency", AccountType.SAVINGS, new BigDecimal("0.04")));

        assertInstanceOf(SavingsAccount.class, dataAccess.savedAccount);
        assertEquals(new BigDecimal("0.04"),
                ((SavingsAccount) dataAccess.savedAccount).getAnnualInterestRate());
    }

    @Test
    void trimsAccountNameBeforeCheckingAndSaving() {
        interactor.execute(input("  Travel  ", AccountType.CASH, null));

        assertEquals("Travel", dataAccess.savedAccount.getAccountName());
        assertEquals("Travel", dataAccess.checkedAccountName);
    }

    @Test
    void rejectsNegativeProfileId() {
        interactor.execute(new CreateAccountInputData(-1, "Wallet", AccountType.CASH, "CAD", null));

        assertEquals("You must be logged in to create an account.", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsBlankAccountName() {
        interactor.execute(input("  ", AccountType.CASH, null));

        assertEquals("Account name cannot be empty.", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsInvalidCurrencyCode() {
        interactor.execute(new CreateAccountInputData(5, "Wallet", AccountType.CASH, "ca", null));

        assertEquals("Choose a valid three-letter currency code.", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsSavingsAccountWithoutInterestRate() {
        interactor.execute(input("Savings", AccountType.SAVINGS, null));

        assertEquals("The interest rate must be between 0% to 100%!", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsDuplicateAccountName() {
        dataAccess.nameAlreadyExists = true;

        interactor.execute(input("Wallet", AccountType.CASH, null));

        assertEquals("You already have an account with that name.", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsMissingProfile() {
        dataAccess.profile = null;

        interactor.execute(input("Wallet", AccountType.CASH, null));

        assertEquals("User profile could not be found.", presenter.failure);
        assertNull(dataAccess.savedAccount);
    }

    @Test
    void rejectsLegacyProfileWithoutPasswordHash() {
        dataAccess.profile = new UserProfile(5, "Legacy", (String) null);

        interactor.execute(input("Wallet", AccountType.CASH, null));

        assertTrue(presenter.failure.contains("legacy profile"));
        assertNull(dataAccess.savedAccount);
    }

    private CreateAccountInputData input(String name, AccountType type, BigDecimal interestRate) {
        return new CreateAccountInputData(5, name, type, "CAD", interestRate);
    }

    private static class RecordingPresenter implements CreateAccountOutputBoundary {
        private CreateAccountOutputData success;
        private String failure;

        @Override
        public void prepareSuccessView(CreateAccountOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class FakeAccountDataAccess implements AccountDataAccessInterface {
        private UserProfile profile = new UserProfile(5, "Test User", "hashed-password");
        private boolean nameAlreadyExists;
        private String checkedAccountName;
        private Account savedAccount;
        private UserProfile savedProfile;

        @Override
        public UserProfile getUserProfile(int profileId) {
            return profile != null && profile.getId() == profileId ? profile : null;
        }

        @Override
        public boolean accountNameExists(int profileId, String accountName) {
            checkedAccountName = accountName;
            return nameAlreadyExists;
        }

        @Override
        public int nextAccountId() {
            return 1;
        }

        @Override
        public void saveAccount(Account account, UserProfile updatedProfile) {
            savedAccount = account;
            savedProfile = updatedProfile;
        }
    }
}
