package use_case.change_currency;

/** Request data for the currency use case. */
public final class ChangeCurrencyInputData {
    public enum Action {
        LOAD_CURRENCY_CODES, LOAD_SYMBOL, LOAD_ACCOUNT_CURRENCY, UPDATE_ACCOUNT_CURRENCY
    }

    private final Action action;
    private final String accountSelection;
    private final String currencyCode;

    private ChangeCurrencyInputData(Action action, String accountSelection, String currencyCode) {
        this.action = action;
        this.accountSelection = accountSelection;
        this.currencyCode = currencyCode;
    }

    public static ChangeCurrencyInputData loadCurrencyCodes() {
        return new ChangeCurrencyInputData(Action.LOAD_CURRENCY_CODES, null, null);
    }

    public static ChangeCurrencyInputData loadSymbol(String currencyCode) {
        return new ChangeCurrencyInputData(Action.LOAD_SYMBOL, null, currencyCode);
    }

    public static ChangeCurrencyInputData loadAccountCurrency(String accountSelection) {
        return new ChangeCurrencyInputData(Action.LOAD_ACCOUNT_CURRENCY, accountSelection, null);
    }

    public static ChangeCurrencyInputData updateAccountCurrency(
            String accountSelection, String currencyCode) {
        return new ChangeCurrencyInputData(
            Action.UPDATE_ACCOUNT_CURRENCY, accountSelection, currencyCode);
    }

    public Action getAction() { return action; }
    public String getAccountSelection() { return accountSelection; }
    public String getCurrencyCode() { return currencyCode; }
}
