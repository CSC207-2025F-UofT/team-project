package interface_adapter.daily_budget;

import java.util.List;
import use_case.daily_budget.DailyBudgetTripOption;

/** The visible trip choices, last valid summary, and feedback. */
public final class DailyBudgetState {
  private final List<DailyBudgetTripOption> trips;
  private final BudgetSummary summary;
  private final String message;
  private final boolean error;

  /**
   * Captures one state of the budget screen.
   *
   * @param trips the available trip choices
   * @param summary the last valid summary, or {@code null} if no day was loaded
   * @param message the feedback to display, or an empty string
   * @param error whether the feedback describes a failure
   */
  DailyBudgetState(
      List<DailyBudgetTripOption> trips, BudgetSummary summary,
      String message, boolean error) {
    this.trips = List.copyOf(trips);
    this.summary = summary;
    this.message = message;
    this.error = error;
  }

  /**
   * Returns the available trip choices.
   *
   * @return the available trip choices
   */
  public List<DailyBudgetTripOption> getTrips() {
    return trips;
  }

  /**
   * Returns the last valid summary, or {@code null} if none was loaded.
   *
   * @return the last valid summary, or {@code null} if none was loaded
   */
  public BudgetSummary getSummary() {
    return summary;
  }

  /**
   * Returns the feedback text, or an empty string if there is no feedback.
   *
   * @return the feedback text, or an empty string if there is no feedback
   */
  public String getMessage() {
    return message;
  }

  /**
   * Reports whether the feedback describes an error.
   *
   * @return whether the feedback describes an error
   */
  public boolean hasError() {
    return error;
  }

  /** Display-ready values for the selected day. */
  public static final class BudgetSummary {
    private final String date;
    private final String dailyBudget;
    private final String allowance;
    private final String carryOver;
    private final String spent;
    private final String remaining;
    private final String dayOverage;
    private final String projectedCost;
    private final String totalBudget;
    private final String projectedOverage;
    private final java.util.List<String> categoryLines;
    private final int dailyProgress;
    private final int tripProgress;
    private final boolean dayOverBudget;
    private final boolean tripOverBudget;

    public BudgetSummary(String date, String dailyBudget, String allowance, String carryOver,
        String spent, String remaining, String dayOverage, String projectedCost,
        String totalBudget, String projectedOverage, java.util.List<String> categoryLines,
        int dailyProgress, int tripProgress, boolean dayOverBudget, boolean tripOverBudget) {
      this.date = date; this.dailyBudget = dailyBudget; this.allowance = allowance;
      this.carryOver = carryOver; this.spent = spent; this.remaining = remaining;
      this.dayOverage = dayOverage; this.projectedCost = projectedCost;
      this.totalBudget = totalBudget; this.projectedOverage = projectedOverage;
      this.categoryLines = List.copyOf(categoryLines); this.dailyProgress = dailyProgress;
      this.tripProgress = tripProgress; this.dayOverBudget = dayOverBudget;
      this.tripOverBudget = tripOverBudget;
    }
    public String getDate() { return date; }
    public String getDailyBudget() { return dailyBudget; }
    public String getAllowance() { return allowance; }
    public String getCarryOver() { return carryOver; }
    public String getSpent() { return spent; }
    public String getRemaining() { return remaining; }
    public String getDayOverage() { return dayOverage; }
    public String getProjectedCost() { return projectedCost; }
    public String getTotalBudget() { return totalBudget; }
    public String getProjectedOverage() { return projectedOverage; }
    public java.util.List<String> getCategoryLines() { return categoryLines; }
    public int getDailyProgress() { return dailyProgress; }
    public int getTripProgress() { return tripProgress; }
    public boolean isDayOverBudget() { return dayOverBudget; }
    public boolean isTripOverBudget() { return tripOverBudget; }
  }
}
