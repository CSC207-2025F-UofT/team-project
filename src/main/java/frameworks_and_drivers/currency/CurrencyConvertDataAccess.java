package frameworks_and_drivers.currency;
import use_case.change_currency.CurrencyConvertDataAccessInterface;

public class CurrencyConvertDataAccess implements CurrencyConvertDataAccessInterface {
  private float balance;
  private String defaultCurrency;
  private String updatedCurrency;
  private float exchangeRate;

  public CurrencyConvertDataAccess(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    this.balance = balance;
    this.defaultCurrency = defaultCurrency;
    this.updatedCurrency = updatedCurrency;
    this.exchangeRate = exchangeRate;
  }

  @Override
  public float getConvertedAmount(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    if (defaultCurrency.equals(updatedCurrency)) {
      return balance;
    } else {
      return balance * exchangeRate;
    }
  }

  @Override
  public float getBalance(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    CurrencyConvertDataAccess thisData = new CurrencyConvertDataAccess(balance, defaultCurrency, updatedCurrency, exchangeRate);
    return thisData.balance;}

  @Override
  public String getDefaultCurrency(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    CurrencyConvertDataAccess thisData = new CurrencyConvertDataAccess(balance, defaultCurrency, updatedCurrency, exchangeRate);
    return thisData.defaultCurrency;}

  @Override
  public String getUpdatedCurrency(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    CurrencyConvertDataAccess thisData = new CurrencyConvertDataAccess(balance, defaultCurrency, updatedCurrency, exchangeRate);
    return thisData.updatedCurrency;}

  @Override
  public float getExchangeRate(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    CurrencyConvertDataAccess thisData = new CurrencyConvertDataAccess(balance, defaultCurrency, updatedCurrency, exchangeRate);
    return thisData.exchangeRate;}

}
