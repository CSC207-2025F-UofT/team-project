package interface_adapter.change_currency;

import use_case.change_currency.ChangeCurrencyInputBoundary;
import use_case.change_currency.ChangeCurrencyInputData;
import java.time.LocalDate;

/** Receives currency-related requests from the view. */
public final class ChangeCurrencyController {
    private final ChangeCurrencyInputBoundary inputBoundary;
    public ChangeCurrencyController(ChangeCurrencyInputBoundary inputBoundary) { this.inputBoundary = inputBoundary; }
    public void loadCurrencyCodes() { inputBoundary.execute(ChangeCurrencyInputData.loadCurrencyCodes()); }
    public void loadSymbol(String code) { inputBoundary.execute(ChangeCurrencyInputData.loadSymbol(code)); }
    public void loadAccountCurrency(int id, String selection) {
        inputBoundary.execute(ChangeCurrencyInputData.loadAccountCurrency(id, selection));
    }
    public void loadExchangeRates(String code, LocalDate start, LocalDate end) {
        inputBoundary.execute(ChangeCurrencyInputData.loadExchangeRates(code, start, end));
    }
    public void updateAccountCurrency(int id, String selection, String code) {
        inputBoundary.execute(ChangeCurrencyInputData.updateAccountCurrency(id, selection, code));
    }
}
