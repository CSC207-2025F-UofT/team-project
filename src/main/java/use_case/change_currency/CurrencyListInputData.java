package use_case.change_currency;

public class CurrencyListInputData {
  String source = "data/Currencies.json";

  public CurrencyListInputData(String source) {
    this.source = source;
  }

  public String getSource() {
    CurrencyListInputData thisData = new CurrencyListInputData(source);
    return thisData.source;
  }
}
