package interface_adapter.change_currency;

/** Currency state exposed to the Swing view. */
public final class ChangeCurrencyViewModel {
    private String[] currencyCodes = new String[0];
    private String symbol = "";
    private String accountCurrency = "";
    private String message = "";
    private boolean error;

    public String[] getCurrencyCodes() { return currencyCodes.clone(); }
    public String getSymbol() { return symbol; }
    public String getAccountCurrency() { return accountCurrency; }
    public String getMessage() { return message; }
    public boolean isError() { return error; }

    void setCurrencyCodes(String[] value) {
        currencyCodes = value == null ? new String[0] : value.clone();
    }
    void setSymbol(String value) { symbol = value == null ? "" : value; }
    void setAccountCurrency(String value) { accountCurrency = value == null ? "" : value; }
    void setMessage(String value) { message = value == null ? "" : value; }
    void setError(boolean value) { error = value; }
}
