package use_case.change_currency;

public interface ChangeCurrencyOutputBoundary {
    void present(ChangeCurrencyOutputData outputData);
    void presentError(String message);
}
