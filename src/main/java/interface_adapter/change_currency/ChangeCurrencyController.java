package interface_adapter.change_currency;

import use_case.change_currency.ChangeCurrencyInputBoundary;
import use_case.change_currency.ChangeCurrencyInputData;
import java.time.LocalDate;

/** Receives currency-related requests from the view. */
public final class ChangeCurrencyController {
    private final ChangeCurrencyInputBoundary inputBoundary;

    public ChangeCurrencyController(ChangeCurrencyInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    public void loadCurrencyCodes() {
        inputBoundary.execute(ChangeCurrencyInputData.loadCurrencyCodes());
    }

    public void loadSymbol(String currencyCode) {
        inputBoundary.execute(ChangeCurrencyInputData.loadSymbol(currencyCode));
    }

    public void loadAccountCurrency(String accountSelection) {
        inputBoundary.execute(ChangeCurrencyInputData.loadAccountCurrency(accountSelection));
    }

    public void loadExchangeRates(String currencyCode, LocalDate startDate, LocalDate endDate) {
        inputBoundary.execute(
            ChangeCurrencyInputData.loadExchangeRates(currencyCode, startDate, endDate));
    }

    public void updateAccountCurrency(String accountSelection, String currencyCode) {
        inputBoundary.execute(
            ChangeCurrencyInputData.updateAccountCurrency(accountSelection, currencyCode));
    }
}
