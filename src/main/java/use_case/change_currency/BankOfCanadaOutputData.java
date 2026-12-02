package use_case.change_currency;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BankOfCanadaOutputData {

  private String currencyCode;
  private LocalDate date;
  private BigDecimal exchangeRate;

  public BankOfCanadaOutputData(String currencyCode, LocalDate date, BigDecimal exchangeRate) {
    this.currencyCode = currencyCode;
    this.date = date;
    this.exchangeRate = exchangeRate;
  }

  public String getCurrencyCode() {
    return this.currencyCode;
  }

  public BigDecimal getExchangeRate() {
    return this.exchangeRate;
  }

  public LocalDate getDate() {
    return this.date;
  }
}
