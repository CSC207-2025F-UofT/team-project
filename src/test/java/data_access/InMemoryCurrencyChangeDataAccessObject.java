package data_access;

import use_case.change_currency.ChangeCurrencyDataAccessInterface;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class InMemoryCurrencyChangeDataAccessObject implements ChangeCurrencyDataAccessInterface {
  private final Map<String, String> currencies = new HashMap<>();
  private final Map<String, String> accountCurrencies = new HashMap<>();
  private final Map<String, NavigableMap<LocalDate, BigDecimal>> exchangeRates = new HashMap<>();

  @Override
  public String[] getCurrencyCodes() {
    return currencies.keySet().toArray(new String[0]);
  }

  @Override
  public String getSymbol(String currencyCode) {
    return currencies.get(currencyCode);
  }

  @Override
  public String getAccountCurrency(int userProfileId, String accountSelection) {
    return accountCurrencies.get(userProfileId + "-" + accountSelection);
  }

  @Override
  public void updateAccountCurrency(int userProfileId, String accountSelection, String currencyCode) {
    accountCurrencies.put(userProfileId + "-" + accountSelection, currencyCode);
  }

  @Override
  public NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(String currencyCode, LocalDate startDate, LocalDate endDate) {
    NavigableMap<LocalDate, BigDecimal> currencyMap = this.exchangeRates.get(currencyCode);

    if (currencyMap == null) {
      throw new IllegalArgumentException("Unsupported currency code.");
    }

    NavigableMap<LocalDate, BigDecimal> slicedMap = new TreeMap<>();

    for (LocalDate date: currencyMap.keySet()) {
      if ((date.isBefore(endDate) || date.isEqual(endDate)) && (date.isAfter(startDate) || date.equals(startDate))) {
        slicedMap.put(date, currencyMap.get(date));
      }
    }
    return slicedMap;
  }

  public void setCurrencySymbol(String currencyCode, String currencySymbol) {
    this.currencies.put(currencyCode, currencySymbol);
  }

  public void setAccountCurrencies(int userProfileId, String accountSelection, String currencyCode) {
    accountCurrencies.put(userProfileId + "-" + accountSelection, currencyCode);
  }

  public void setExchangeRates(String[] currencies, BigDecimal[][] rates, LocalDate[] dates) {

    Map<String, NavigableMap<LocalDate, BigDecimal>> totalMap = new TreeMap<>();
    for (int i = 0; i < currencies.length; i++) {
      NavigableMap<LocalDate, BigDecimal> currencyMap = new TreeMap<>();
      for (int j = 0; j < rates[i].length; j++) {
        currencyMap.put(dates[j], rates[i][j]);
      }
      totalMap.put(currencies[i], currencyMap);
    }
    this.exchangeRates.clear();
    this.exchangeRates.putAll(totalMap);
  }
}
