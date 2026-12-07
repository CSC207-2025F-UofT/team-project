package use_case.create_account;

import entity.AccountType;
import java.math.BigDecimal;

/** Input prepared by the Create Account controller. New accounts always start at zero. */
public final class CreateAccountInputData {
    private final int userProfileId;
    private final String accountName;
    private final AccountType accountType;
    private final String currencyCode;
    private final BigDecimal interestRate;

    public CreateAccountInputData(int userProfileId, String accountName,
                                  AccountType accountType, String currencyCode, BigDecimal interestRate) {
        this.userProfileId = userProfileId;
        this.accountName = accountName;
        this.accountType = accountType;
        this.currencyCode = currencyCode;
        this.interestRate = interestRate;
    }

    public int getUserProfileId() { return userProfileId; }
    public String getAccountName() { return accountName; }
    public AccountType getAccountType() { return accountType; }
    public String getCurrencyCode() { return currencyCode; }
    public BigDecimal getInterestRate() {return interestRate;}
}
