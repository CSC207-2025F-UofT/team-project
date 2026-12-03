package use_case.change_currency;

import java.time.LocalDate;

/** Request data for the currency use case. */
public final class ChangeCurrencyInputData {
    public enum Action {
        LOAD_CURRENCY_CODES, LOAD_SYMBOL, LOAD_ACCOUNT_CURRENCY, UPDATE_ACCOUNT_CURRENCY,
        LOAD_EXCHANGE_RATE_RANGE
    }

    private final Action action;
    private final String accountSelection;
    private final String currencyCode;
    private final LocalDate startDate;
    private final LocalDate endDate;

    private ChangeCurrencyInputData(Action action, String accountSelection, String currencyCode,
                                    LocalDate startDate, LocalDate endDate) {
        this.action = action;
        this.accountSelection = accountSelection;
        this.currencyCode = currencyCode;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static ChangeCurrencyInputData loadCurrencyCodes() {
        return new ChangeCurrencyInputData(Action.LOAD_CURRENCY_CODES, null, null, null, null);
    }

    public static ChangeCurrencyInputData loadSymbol(String currencyCode) {
        return new ChangeCurrencyInputData(Action.LOAD_SYMBOL, null, currencyCode, null, null);
    }

    public static ChangeCurrencyInputData loadAccountCurrency(String accountSelection) {
        return new ChangeCurrencyInputData(Action.LOAD_ACCOUNT_CURRENCY, accountSelection, null, null, null);
    }

    public static ChangeCurrencyInputData updateAccountCurrency(
            String accountSelection, String currencyCode) {
        return new ChangeCurrencyInputData(
            Action.UPDATE_ACCOUNT_CURRENCY, accountSelection, currencyCode, null, null);
    }

    public static ChangeCurrencyInputData loadExchangeRates(
            String currencyCode, LocalDate startDate, LocalDate endDate) {
        return new ChangeCurrencyInputData(
            Action.LOAD_EXCHANGE_RATE_RANGE, null, currencyCode, startDate.minusDays(7), endDate);
    }

    public Action getAction() { return action; }
    public String getAccountSelection() { return accountSelection; }
    public String getCurrencyCode() { return currencyCode; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}
