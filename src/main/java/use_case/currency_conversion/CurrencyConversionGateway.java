package use_case.currency_conversion;

public interface CurrencyConversionGateway {
    double getExchangeRate(
            String fromCurrency,
            String toCurrency
    );
}
