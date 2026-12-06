package use_case.currency_conversion;

public class CurrencyConversionInputData {
    private final double amount;
    private final String fromCurrency;
    private final String toCurrency;

    public CurrencyConversionInputData(
            double amount,
            String fromCurrency,
            String toCurrency){

        this.amount = amount;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
    }

    public double getAmount() {
        return amount;
    }

    public String getFromCurrency() {
        return fromCurrency;
    }

    public String getToCurrency() {
        return toCurrency;
    }
}
