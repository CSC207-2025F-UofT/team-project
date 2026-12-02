package frameworks_and_drivers.currency;

import use_case.change_currency.CurrencyConvertDataAccessInterface;

/** Holds conversion inputs and performs the original simple conversion operation. */
public class CurrencyConvertDataAccess implements CurrencyConvertDataAccessInterface {
  private final float balance;
  private final String defaultCurrency;
  private final String updatedCurrency;
  private final float exchangeRate;

  public CurrencyConvertDataAccess(float balance, String defaultCurrency,
                                   String updatedCurrency, float exchangeRate) {
    this.balance = balance;
    this.defaultCurrency = defaultCurrency;
    this.updatedCurrency = updatedCurrency;
    this.exchangeRate = exchangeRate;
  }

  @Override
  public float getConvertedAmount(float balance, String defaultCurrency,
                                  String updatedCurrency, float exchangeRate) {
    return defaultCurrency.equals(updatedCurrency) ? balance : balance * exchangeRate;
  }

  @Override
  public float getBalance(float balance, String defaultCurrency,
                          String updatedCurrency, float exchangeRate) {
    return this.balance;
  }

  @Override
  public String getDefaultCurrency(float balance, String defaultCurrency,
                                  String updatedCurrency, float exchangeRate) {
    return this.defaultCurrency;
  }

  @Override
  public String getUpdatedCurrency(float balance, String defaultCurrency,
                                   String updatedCurrency, float exchangeRate) {
    return this.updatedCurrency;
  }

  @Override
  public float getExchangeRate(float balance, String defaultCurrency,
                               String updatedCurrency, float exchangeRate) {
    return this.exchangeRate;
  }
}
