package use_case.change_currency;

import java.time.LocalDate;

/** Request data for the currency use case. */
public final class ChangeCurrencyInputData {
    public enum Action { LOAD_CURRENCY_CODES, LOAD_SYMBOL, LOAD_ACCOUNT_CURRENCY, UPDATE_ACCOUNT_CURRENCY,
        LOAD_EXCHANGE_RATE_RANGE }
    private final Action action;
    private final int userProfileId;
    private final String accountSelection;
    private final String currencyCode;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public ChangeCurrencyInputData(Action action, int userProfileId, String accountSelection,
                                   String currencyCode, LocalDate startDate, LocalDate endDate) {
        this.action = action; this.userProfileId = userProfileId; this.accountSelection = accountSelection;
        this.currencyCode = currencyCode; this.startDate = startDate; this.endDate = endDate;
    }
    public static ChangeCurrencyInputData loadCurrencyCodes() {
        return new ChangeCurrencyInputData(Action.LOAD_CURRENCY_CODES, -1, null, null, null, null);
    }
    public static ChangeCurrencyInputData loadSymbol(String code) {
        return new ChangeCurrencyInputData(Action.LOAD_SYMBOL, -1, null, code, null, null);
    }
    public static ChangeCurrencyInputData loadAccountCurrency(int id, String selection) {
        return new ChangeCurrencyInputData(Action.LOAD_ACCOUNT_CURRENCY, id, selection, null, null, null);
    }
    public static ChangeCurrencyInputData updateAccountCurrency(int id, String selection, String code) {
        return new ChangeCurrencyInputData(Action.UPDATE_ACCOUNT_CURRENCY, id, selection, code, null, null);
    }
    public static ChangeCurrencyInputData loadExchangeRates(String code, LocalDate start, LocalDate end) {
        return new ChangeCurrencyInputData(Action.LOAD_EXCHANGE_RATE_RANGE, -1, null, code, start.minusDays(7), end);
    }
    public Action getAction() { return action; }
    public int getUserProfileId() { return userProfileId; }
    public String getAccountSelection() { return accountSelection; }
    public String getCurrencyCode() { return currencyCode; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}
