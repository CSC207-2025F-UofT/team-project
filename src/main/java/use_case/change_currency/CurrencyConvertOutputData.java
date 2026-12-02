package use_case.change_currency;

public class CurrencyConvertOutputData {

  private float convertedBalance;

  public CurrencyConvertOutputData(float convertedBalance) {
    this.convertedBalance = convertedBalance;
  }

  public float getConvertedBalance() {return this.convertedBalance;}

}
