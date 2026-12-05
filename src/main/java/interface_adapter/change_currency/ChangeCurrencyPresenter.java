package interface_adapter.change_currency;

import use_case.change_currency.ChangeCurrencyOutputBoundary;
import use_case.change_currency.ChangeCurrencyOutputData;

/** Converts use-case output into display state. */
public final class ChangeCurrencyPresenter implements ChangeCurrencyOutputBoundary {
    private final ChangeCurrencyViewModel viewModel;

    public ChangeCurrencyPresenter(ChangeCurrencyViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(ChangeCurrencyOutputData outputData) {
        if (outputData.getCurrencyCodes().length > 0) {
            viewModel.setCurrencyCodes(outputData.getCurrencyCodes());
        }
        if (outputData.getSymbol() != null) viewModel.setSymbol(outputData.getSymbol());
        if (!outputData.getExchangeRates().isEmpty()) {
            viewModel.setExchangeRates(outputData.getExchangeRates());
        }
        if (outputData.getAccountCurrency() != null) {
            viewModel.setAccountCurrency(outputData.getAccountCurrency());
        }
        viewModel.setMessage(outputData.getMessage());
        viewModel.setError(false);
    }

    @Override
    public void presentError(String message) {
        viewModel.setMessage(message == null ? "Currency operation failed." : message);
        viewModel.setError(true);
    }
}
