package use_case.currency_conversion;

public class CurrencyConversionOutputData {
    private final double convertedAmount;
    private final double exchangeRate;
    private final String targetCurrency;

    public CurrencyConversionOutputData(
            double convertedAmount,
            double exchangeRate,
            String targetCurrency){

        this.convertedAmount = convertedAmount;
        this.exchangeRate = exchangeRate;
        this.targetCurrency = targetCurrency;
    }

    public double getConvertedAmount() {
        return convertedAmount;
    }
    public double getExchangeRate() {
        return exchangeRate;
    }
    public String getTargetCurrency() {
        return targetCurrency;
    }
}
