package interface_adapter.change_currency;

public class CurrencyWriterViewModel {
  private int profileID;
  private int accountID;
  private String changedCurrency;


  public CurrencyWriterViewModel(int profileID, int accountID, String changedCurrency) {
    this.profileID = profileID;
    this.accountID = accountID;
    this.changedCurrency = changedCurrency;
  }

  public String getChangedCurrency() {
    return this.changedCurrency;
  }

  public int getProfileID() {
    return this.profileID;
  }

  public int getAccountID() {
    return this.accountID;
  }

  public void setChangedCurrency(String changedCurrency) {
    this.changedCurrency = changedCurrency;
  }

  public void setProfileID(int profileID) {
    this.profileID = profileID;
  }

  public void setAccountID(int accountID) {
    this.accountID = accountID;
  }
}
