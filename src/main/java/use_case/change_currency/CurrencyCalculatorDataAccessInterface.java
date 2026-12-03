package use_case.change_currency;

import java.util.ArrayList;

public interface CurrencyCalculatorDataAccessInterface {
  public float getTotalBalance();
  public ArrayList<Float> getBalanceList();
  public void addBalance(float cost, ArrayList<Float> balanceList);
}
