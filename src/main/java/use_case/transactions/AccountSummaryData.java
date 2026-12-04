package use_case.transactions;

import entity.AccountType;
import java.math.BigDecimal;

/** Read-only account details prepared by the data-access boundary for dashboard display. */
public final class AccountSummaryData {
    private final AccountType accountType;
    private final BigDecimal balance;
    private final String currency;

    public AccountSummaryData(AccountType accountType, BigDecimal balance, String currency) {
        this.accountType = accountType;
        this.balance = balance;
        this.currency = currency;
    }

    public AccountType getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
}
