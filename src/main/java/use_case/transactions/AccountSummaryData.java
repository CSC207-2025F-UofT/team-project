package use_case.transactions;

import entity.AccountType;
import java.math.BigDecimal;

/** Read-only account details prepared by the data-access boundary for dashboard display. */
public final class AccountSummaryData {
    private final AccountType accountType;
    private final BigDecimal balance;
    private final String currency;
    private final BigDecimal interestRate;

    public AccountSummaryData(AccountType accountType, BigDecimal balance, String currency, BigDecimal interestRate) {
        this.accountType = accountType;
        this.balance = balance;
        this.currency = currency;
        this.interestRate = interestRate;
    }

    public AccountType getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
    public BigDecimal getInterestRate() {return this.interestRate;}
}
