package use_case.create_account;

import entity.Account;
import entity.AccountType;
import entity.CashAccount;
import entity.ChequingAccount;
import entity.SavingsAccount;
import entity.UserProfile;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Creates a typed financial account and associates it with an existing profile. */
public final class CreateAccountInteractor implements CreateAccountInputBoundary {
    private final AccountDataAccessInterface dataAccess;
    private final CreateAccountOutputBoundary presenter;
    public CreateAccountInteractor(AccountDataAccessInterface dataAccess, CreateAccountOutputBoundary presenter) {
        this.dataAccess = dataAccess; this.presenter = presenter;
    }

    @Override
    public void execute(CreateAccountInputData input) {
        try {
            if (input.getUserProfileId() < 0) {
                presenter.prepareFailView("You must be logged in to create an account."); return;
            }
            if (input.getAccountName() == null || input.getAccountName().isBlank()) {
                presenter.prepareFailView("Account name cannot be empty."); return;
            }
            if (input.getAccountType() == null) {
                presenter.prepareFailView("Choose an account type."); return;
            }
            if (input.getCurrencyCode() == null || !input.getCurrencyCode().matches("[A-Z]{3}")) {
                presenter.prepareFailView("Choose a valid three-letter currency code."); return;
            }
            if (input.getAccountType().equals(AccountType.SAVINGS) && (input.getInterestRate() == null || input.getInterestRate().compareTo(BigDecimal.ONE) > 0 || input.getInterestRate().compareTo(BigDecimal.ZERO) < 0)) {
                presenter.prepareFailView("The interest rate must be between 0% to 100%!"); return;
            }

            UserProfile profile = dataAccess.getUserProfile(input.getUserProfileId());
            if (profile == null) { presenter.prepareFailView("User profile could not be found."); return; }
            if (profile.getPasswordHash() == null || profile.getPasswordHash().isBlank()) {
                presenter.prepareFailView("This legacy profile has no login credentials. Please sign up for a new profile.");
                return;
            }
            String name = input.getAccountName().trim();
            if (dataAccess.accountNameExists(profile.getId(), name)) {
                presenter.prepareFailView("You already have an account with that name."); return;
            }

            int id = dataAccess.nextAccountId();
            Account account;
            switch (input.getAccountType()) {
                case SAVINGS:
                    account = new SavingsAccount(id, profile.getId(), name, BigDecimal.ZERO, input.getCurrencyCode(), input.getInterestRate(), LocalDateTime.now());
                    break;
                case CHEQUING:
                    account = new ChequingAccount(id, profile.getId(), name, BigDecimal.ZERO, input.getCurrencyCode());
                    break;
                case CASH:
                    account = new CashAccount(id, profile.getId(), name, BigDecimal.ZERO, input.getCurrencyCode());
                    break;
                default: throw new IllegalArgumentException("Unsupported account type.");
            }
            profile.addAccount(account);
            dataAccess.saveAccount(account, profile);
            presenter.prepareSuccessView(new CreateAccountOutputData(account.getAccountID(), account.getAccountName(), false));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            presenter.prepareFailView(exception.getMessage() == null
                ? "Unable to create the account." : exception.getMessage());
        }
    }
}
