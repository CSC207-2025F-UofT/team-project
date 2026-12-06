package interface_adapter.currency_conversion;

import use_case.currency_conversion.CurrencyConversionOutputBoundary;
import use_case.currency_conversion.CurrencyConversionOutputData;

public class CurrencyConversionPresenter
        implements CurrencyConversionOutputBoundary {

    private final CurrencyConversionViewModel viewModel;

    public CurrencyConversionPresenter(
            CurrencyConversionViewModel viewModel){
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CurrencyConversionOutputData outputData){
        String result = String.format(
                "%.2f %s",
                outputData.getConvertedAmount(),
                outputData.getTargetCurrency()
        );

        viewModel.setExchangeRate(
                String.format(
                        java.util.Locale.US,
                        "1 CAD = %.4f %s",
                        outputData.getExchangeRate(),
                        outputData.getTargetCurrency()
                )
        );
        viewModel.setResult(result);
        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage){
        viewModel.setResult("");
        viewModel.setExchangeRate("");
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
