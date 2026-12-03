package use_case.change_currency;

import java.util.ArrayList;

public class CurrencyCalculatorOutputData {

  private float totalBalance;
  private ArrayList<Float> balanceList;

  public CurrencyCalculatorOutputData(float totalBalance, ArrayList<Float> balanceList) {
    this.totalBalance = totalBalance;
    this.balanceList = balanceList;
  }

  public float getTotalBalance() {return this.totalBalance;}
  public ArrayList<Float> getBalanceList() {return this.balanceList;}

}
