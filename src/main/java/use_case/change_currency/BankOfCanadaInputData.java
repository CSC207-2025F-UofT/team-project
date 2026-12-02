package use_case.change_currency;
import java.time.LocalDate;

public class BankOfCanadaInputData {
  private LocalDate date;
  private String currencyCode;

  public BankOfCanadaInputData(LocalDate date, String currencyCode) {
    this.date = date;
    this.currencyCode = currencyCode;
  }

  public String getCurrencyCode() {
    return this.currencyCode;
  }

  public LocalDate getDate() {
    return this.date;
  }
}
