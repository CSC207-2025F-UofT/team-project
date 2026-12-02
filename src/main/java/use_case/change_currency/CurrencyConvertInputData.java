package use_case.change_currency;

public class CurrencyConvertInputData {
  private float balance;
  private String defaultCurrency;
  private String updatedCurrency;
  private float exchangeRate;

  public CurrencyConvertInputData(float balance, String defaultCurrency, String updatedCurrency, float exchangeRate) {
    this.balance = balance;
    this.defaultCurrency = defaultCurrency;
    this.updatedCurrency = updatedCurrency;
    this.exchangeRate = exchangeRate;
  }

  public String getDefaultCurrency() {return this.defaultCurrency;}
  public String getUpdatedCurrency() {return this.updatedCurrency;}
  public float getBalance() {return this.balance;}
  public float getExchangeRate() {return this.exchangeRate;}

}
