package interface_adapter.change_currency;

public class CurrencySymbolViewModel {
  private String defaultSymbol = "#";

  public CurrencySymbolViewModel(String currencyCode) {
    this.defaultSymbol = currencyCode;
  }

  public void setDefaultSymbol(String defaultSymbol) {
    this.defaultSymbol = defaultSymbol;
  }

  public String getDefaultSymbol() {
    return this.defaultSymbol;
  }

  public boolean isSuccessful() {
    return !this.defaultSymbol.equals("#");
  }
}
