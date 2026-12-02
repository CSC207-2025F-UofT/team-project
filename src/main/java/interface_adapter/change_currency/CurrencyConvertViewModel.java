package interface_adapter.change_currency;

public class CurrencyConvertViewModel {

  float updatedBalance;

  public CurrencyConvertViewModel(float updatedBalance) {
    this.updatedBalance = updatedBalance;
  }

  public float getUpdatedBalance() {
    return this.updatedBalance;
  }

  public void setUpdatedBalance(float updatedBalance) {
    this.updatedBalance = updatedBalance;
  }
}
