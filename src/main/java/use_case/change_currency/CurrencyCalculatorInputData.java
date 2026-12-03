package use_case.change_currency;

import java.util.ArrayList;

public class CurrencyCalculatorInputData {
  private ArrayList<Float> balanceList;

  public CurrencyCalculatorInputData(ArrayList<Float> balanceList) {
    this.balanceList = balanceList;
  }

  public ArrayList<Float> getBalanceList(ArrayList<Float> balanceList) {
    CurrencyCalculatorInputData inputData = new CurrencyCalculatorInputData(balanceList);
    return inputData.balanceList;
  }

}
