package use_case.change_currency;

/** Result data passed from the use case to the presenter. */
public final class ChangeCurrencyOutputData {
    private final String[] currencyCodes;
    private final String symbol;
    private final String accountCurrency;
    private final String message;

    public ChangeCurrencyOutputData(
            String[] currencyCodes, String symbol, String accountCurrency, String message) {
        this.currencyCodes = currencyCodes == null ? new String[0] : currencyCodes.clone();
        this.symbol = symbol;
        this.accountCurrency = accountCurrency;
        this.message = message == null ? "" : message;
    }

    public String[] getCurrencyCodes() { return currencyCodes.clone(); }
    public String getSymbol() { return symbol; }
    public String getAccountCurrency() { return accountCurrency; }
    public String getMessage() { return message; }
}
