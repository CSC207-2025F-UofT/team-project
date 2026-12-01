package use_case.change_currency;

import frameworks_and_drivers.currency.CurrencyConvertDataAccess;

public interface CurrencyConvertDataAccessInterface {
  float getConvertedAmount(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate);

  public float getBalance(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate);

  public String getDefaultCurrency(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate);

  public String getUpdatedCurrency(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate);

  public float getExchangeRate(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate);

}
