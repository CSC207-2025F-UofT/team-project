package use_case.currency;

import java.io.IOException;

/** Currency operations required by the dashboard. */
public interface CurrencyService {
    String[] getCurrencyCodes();
    String getSymbol(String currencyCode);
    String getAccountCurrency(String accountSelection) throws IOException;
    void updateAccountCurrency(String accountSelection, String currencyCode) throws IOException;
}
