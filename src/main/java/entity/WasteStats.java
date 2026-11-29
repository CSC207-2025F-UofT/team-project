package entity;

//Lifetime purchase, usage, and waste statistics for a food.
public class WasteStats {

  private final String food;
  private final int timesPurchased;
  private final int timesUsed;
  private final int timesDiscarded;

  public WasteStats(String food, int timesPurchased,
                    int timesUsed, int timesDiscarded) {
    this.food = food;
    this.timesPurchased = timesPurchased;
    this.timesUsed = timesUsed;
    this.timesDiscarded = timesDiscarded;
  }

  public String getFood() {
    return food;
  }

  public int getTimesPurchased() {
    return timesPurchased;
  }

  public int getTimesUsed() {
    return timesUsed;
  }

  public int getTimesDiscarded() {
    return timesDiscarded;
  }

  public double wasteRate() {
    if (timesPurchased == 0) {
      return 0.0;
    }

    return (double) timesDiscarded / timesPurchased;
  }

  public boolean isFrequentlyWasted() {
    return timesPurchased >= 3 && wasteRate() > 0.5;
  }
}
