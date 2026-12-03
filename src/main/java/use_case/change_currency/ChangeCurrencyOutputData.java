package use_case.change_currency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Result data passed from the use case to the presenter. */
public final class ChangeCurrencyOutputData {
    private final String[] currencyCodes;
    private final String symbol;
    private final String accountCurrency;
    private final String message;
    private final NavigableMap<LocalDate, BigDecimal> exchangeRates;

    public ChangeCurrencyOutputData(
            String[] currencyCodes, String symbol, String accountCurrency, String message) {
        this(currencyCodes, symbol, accountCurrency, message, null);
    }

    public ChangeCurrencyOutputData(String[] currencyCodes, String symbol, String accountCurrency,
            String message, NavigableMap<LocalDate, BigDecimal> exchangeRates) {
        this.currencyCodes = currencyCodes == null ? new String[0] : currencyCodes.clone();
        this.symbol = symbol;
        this.accountCurrency = accountCurrency;
        this.message = message == null ? "" : message;
        this.exchangeRates = exchangeRates == null ? new TreeMap<>() : new TreeMap<>(exchangeRates);
    }

    public String[] getCurrencyCodes() { return currencyCodes.clone(); }
    public String getSymbol() { return symbol; }
    public String getAccountCurrency() { return accountCurrency; }
    public String getMessage() { return message; }
    public NavigableMap<LocalDate, BigDecimal> getExchangeRates() {
        return new TreeMap<>(exchangeRates);
    }
}
