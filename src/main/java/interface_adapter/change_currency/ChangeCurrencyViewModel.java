package interface_adapter.change_currency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Currency state exposed to the Swing view. */
public final class ChangeCurrencyViewModel {
    private String[] currencyCodes = new String[0];
    private String symbol = "";
    private String accountCurrency = "";
    private String message = "";
    private boolean error;
    private NavigableMap<LocalDate, BigDecimal> exchangeRates = new TreeMap<>();

    public String[] getCurrencyCodes() { return currencyCodes.clone(); }
    public String getSymbol() { return symbol; }
    public String getAccountCurrency() { return accountCurrency; }
    public String getMessage() { return message; }
    public boolean isError() { return error; }
    public NavigableMap<LocalDate, BigDecimal> getExchangeRates() {
        return new TreeMap<>(exchangeRates);
    }

    void setCurrencyCodes(String[] value) {
        currencyCodes = value == null ? new String[0] : value.clone();
    }
    void setSymbol(String value) { symbol = value == null ? "" : value; }
    void setAccountCurrency(String value) { accountCurrency = value == null ? "" : value; }
    void setMessage(String value) { message = value == null ? "" : value; }
    void setError(boolean value) { error = value; }
    void setExchangeRates(NavigableMap<LocalDate, BigDecimal> value) {
        exchangeRates = value == null ? new TreeMap<>() : new TreeMap<>(value);
    }
}
