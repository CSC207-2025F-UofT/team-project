package use_case.change_currency;

public class CurrencyWriterOutputData {
  private int profileID;
  private int accountID;
  private String changedCurrency;

  public CurrencyWriterOutputData(int profileID, int accountID, String changedCurrency) {
    this.profileID = profileID;
    this.accountID = accountID;
    this.changedCurrency = changedCurrency;
  }

  public int getProfileID() {
    return this.profileID;
  }

  public int getAccountID() {
    return this.accountID;
  }

  public String getChangedCurrency() {
    return this.changedCurrency;
  }
}
