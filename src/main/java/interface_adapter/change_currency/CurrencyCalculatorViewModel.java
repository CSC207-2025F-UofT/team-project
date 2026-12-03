package interface_adapter.change_currency;

import java.util.ArrayList;

public class CurrencyCalculatorViewModel {

  private float totalBalance;
  private ArrayList<Float> balanceList;

  public CurrencyCalculatorViewModel(float totalBalance, ArrayList<Float> balanceList) {
    this.totalBalance = totalBalance;
    this.balanceList = balanceList;
  }

  public float getTotalBalance() {return this.totalBalance;}
  public ArrayList<Float> getBalanceList() {return this.balanceList;}

  public void setTotalBalance(float totalBalance) {
    this.totalBalance = totalBalance;
  }

  public void setBalanceList(ArrayList<Float> balanceList) {
    this.balanceList = balanceList;
  }
}
