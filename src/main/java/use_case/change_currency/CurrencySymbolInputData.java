package use_case.change_currency;

public class CurrencySymbolInputData {
  private String currencyCode;
  private String source =  "data/Currencies.json";

  public CurrencySymbolInputData(String source, String currencyCode) {
    this.currencyCode = currencyCode;
    this.source = source;
  }

  public String getSource() {
    return this.source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public String getCurrencyCode() {

    return this.currencyCode;
  }

  public void setCurrencyCode(String currencyCode) {
    this.currencyCode = currencyCode;
  }
}
