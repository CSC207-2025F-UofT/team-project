package interface_adapter.currency_conversion;

import use_case.currency_conversion.CurrencyConversionInputBoundary;
import use_case.currency_conversion.CurrencyConversionInputData;

public class CurrencyConversionController {
    private final CurrencyConversionInputBoundary interactor;

    public CurrencyConversionController(
            CurrencyConversionInputBoundary interactor){
        this.interactor = interactor;
    }

    public void execute(
            double amount,
            String fromCurrency,
            String toCurrency){
        CurrencyConversionInputData inputData =
                new CurrencyConversionInputData(
                        amount, fromCurrency, toCurrency);
        interactor.execute(inputData);
    }
}
