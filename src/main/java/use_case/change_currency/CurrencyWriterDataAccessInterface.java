package use_case.change_currency;

import java.io.IOException;

public interface CurrencyWriterDataAccessInterface {
  public String writeNewCurrency(int profileID, int accountID, String source, String changedCurrency) throws IOException;
  public int getProfileID(int profileID, int accountID, String source, String changedCurrency);
  public int getAccountID(int profileID, int accountID, String source, String changedCurrency);
  public String getChangedCurrency(int profileID, int accountID, String source, String changedCurrency);
  public String getSource(int profileID, int accountID, String source, String changedCurrency);
}


