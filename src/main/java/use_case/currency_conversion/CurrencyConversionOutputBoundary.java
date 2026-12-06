package use_case.currency_conversion;

public interface CurrencyConversionOutputBoundary {

    void prepareSuccessView(CurrencyConversionOutputData outputData);

    void prepareFailView(String errorMessage);
}