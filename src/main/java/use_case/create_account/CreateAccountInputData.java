package use_case.create_account;

import entity.AccountType;

/** Input prepared by the Create Account controller. New accounts always start at zero. */
public final class CreateAccountInputData {
    private final int userProfileId;
    private final String accountName;
    private final AccountType accountType;
    private final String currencyCode;

    public CreateAccountInputData(int userProfileId, String accountName,
                                  AccountType accountType, String currencyCode) {
        this.userProfileId = userProfileId;
        this.accountName = accountName;
        this.accountType = accountType;
        this.currencyCode = currencyCode;
    }

    public int getUserProfileId() { return userProfileId; }
    public String getAccountName() { return accountName; }
    public AccountType getAccountType() { return accountType; }
    public String getCurrencyCode() { return currencyCode; }
}
