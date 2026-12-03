package frameworks_and_drivers.currency;

import use_case.change_currency.CurrencyCalculatorDataAccessInterface;

import java.util.ArrayList;

public class CurrencyCalculatorDataAccess implements CurrencyCalculatorDataAccessInterface {

  private ArrayList<Float> balanceList;
  private float totalBalance;

  public CurrencyCalculatorDataAccess(ArrayList<Float> balanceList) {
    this.balanceList = balanceList;
    this.totalBalance = 0;

    for (int i = 0; i < this.balanceList.size(); i++) {
      this.totalBalance += this.balanceList.get(i);
    }
    }

  @Override
  public float getTotalBalance() {
    CurrencyCalculatorDataAccess thisData = new CurrencyCalculatorDataAccess(balanceList);
    return thisData.totalBalance;
  }

  @Override
  public ArrayList<Float> getBalanceList() {
    CurrencyCalculatorDataAccess thisData = new CurrencyCalculatorDataAccess(balanceList);
    return thisData.balanceList;
  }

  @Override
  public void addBalance(float cost, ArrayList<Float> balanceList) {
    ArrayList<Float> oldList = this.getBalanceList();
    oldList.add(cost);
    this.balanceList = oldList;
    CurrencyCalculatorDataAccess thisData = new CurrencyCalculatorDataAccess(oldList);
    this.totalBalance = thisData.getTotalBalance();
  }
}
