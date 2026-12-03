package use_case.change_currency;

public class CurrencyWriterInputData {
  private int profileID;
  private int accountID;
  private String source = "data/Profiles.json";
  private String changedCurrency;

  public CurrencyWriterInputData(int profileID, int accountID, String changedCurrency, String source) {
    this.profileID = profileID;
    this.accountID = accountID;
    this.changedCurrency = changedCurrency;
    this.source = source;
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

  public String getSource() {
    return this.source;
  }
}
