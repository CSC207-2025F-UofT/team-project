package use_case.currency_conversion;

public class CurrencyConversionInteractor
        implements CurrencyConversionInputBoundary{
    private final CurrencyConversionGateway gateway;
    private final CurrencyConversionOutputBoundary presenter;

    public CurrencyConversionInteractor(
            CurrencyConversionGateway gateway,
            CurrencyConversionOutputBoundary presenter){

        this.gateway = gateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(CurrencyConversionInputData inputData){

        if(!Double.isFinite(inputData.getAmount())||inputData.getAmount()<0){
            presenter.prepareFailView("Invalid amount.");
            return;
        }

        double rate;
        try{
            rate = gateway.getExchangeRate(
                    inputData.getFromCurrency(),
                    inputData.getToCurrency()
            );
        }catch (RuntimeException e){
            presenter.prepareFailView("unable to retrieve the exchange rate.");
            return;
        }

            if (!Double.isFinite(rate)||rate<0) {
                presenter.prepareFailView("Invalid exchange rate.");
                return;
            }

            double convertedAmount = inputData.getAmount()*rate;
            if (!Double.isFinite(convertedAmount)) {
                presenter.prepareFailView("Converted amount is too large.");
                return;
            }

            CurrencyConversionOutputData outputData =
                    new CurrencyConversionOutputData(convertedAmount,rate,inputData.getToCurrency());
            presenter.prepareSucccessView(outputData);
    }
}
