package use_case.change_currency;
import frameworks_and_drivers.currency.BankOfCanadaDataAccess;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface BankOfCanadaDataAccessInterface {
  public BigDecimal getCadPerUnit(String CurrencyCode, LocalDate date) throws IOException, InterruptedException;
  public String getCurrencyCode(String CurrencyCode, LocalDate date) throws IOException, InterruptedException;
  public LocalDate getDate(String CurrencyCode, LocalDate date) throws IOException, InterruptedException;
  public BigDecimal exchangeCurrency(BankOfCanadaDataAccess fromCurrency, BankOfCanadaDataAccess toCurrency) throws IOException, InterruptedException;
}
