package use_case.change_currency;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NavigableMap;

/** Outward-facing contract for currency metadata and authenticated account currency persistence. */
public interface ChangeCurrencyDataAccessInterface {
    String[] getCurrencyCodes();
    String getSymbol(String currencyCode);
    String getAccountCurrency(int userProfileId, String accountSelection) throws IOException;
    void updateAccountCurrency(int userProfileId, String accountSelection, String currencyCode) throws IOException;
    NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(
        String currencyCode, LocalDate startDate, LocalDate endDate) throws IOException;
}
