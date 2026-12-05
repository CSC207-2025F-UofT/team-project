package use_case.currency_conversion;

public interface CurrencyConversionOutputBoundary {
    void prepareSucccessView(CurrencyConversionOutputData outputDate);
    void prepareFailView(String errorMessage);
}
