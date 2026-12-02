package interface_adapter.change_currency;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BankOfCanadaViewModel {
  private String currencyCode;
  private LocalDate date;
  private BigDecimal exchangeRate;

  public BankOfCanadaViewModel(String currencyCode, LocalDate date, BigDecimal exchangeRate) {
    this.currencyCode = currencyCode;
    this.date = date;
    this.exchangeRate = exchangeRate;
  }

  public String getCurrencyCode() {
    return this.currencyCode;
  }

  public LocalDate getDate() {
    return this.date;
  }

  public BigDecimal getExchangeRate() {
    return this.exchangeRate;
  }

  public void setCurrencyCode(String currencyCode) {
    this.currencyCode = currencyCode;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public void setExchangeRate(BigDecimal exchangeRate) {
    this.exchangeRate = exchangeRate;
  }
}
