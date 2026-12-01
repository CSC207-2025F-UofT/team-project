package use_case.log_expense;

import entity.Expense;
import java.util.List;

/** Output data describing the selected trip and the other trips the user can switch to. */
public class LogExpenseSelectTripOutputData {

  private final List<LogExpenseTripOption> tripOptions;
  private final String tripId;
  private final String tripName;
  private final String homeCurrency;
  private final List<Expense> expenses;

  /**
   * Creates output data for a trip selection.
   *
   * @param tripOptions every trip the user can switch to
   * @param tripId the id of the selected trip
   * @param tripName the selected trip's name
   * @param homeCurrency the selected trip's home currency code
   * @param expenses the selected trip's expenses
   */
  public LogExpenseSelectTripOutputData(
      List<LogExpenseTripOption> tripOptions,
      String tripId,
      String tripName,
      String homeCurrency,
      List<Expense> expenses) {
    this.tripOptions = List.copyOf(tripOptions);
    this.tripId = tripId;
    this.tripName = tripName;
    this.homeCurrency = homeCurrency;
    this.expenses = List.copyOf(expenses);
  }

  /**
   * Returns the trips the user can switch to.
   *
   * @return an unmodifiable list of trip options
   */
  public List<LogExpenseTripOption> getTripOptions() {
    return tripOptions;
  }

  /**
   * Returns the selected trip's id.
   *
   * @return the trip id
   */
  public String getTripId() {
    return tripId;
  }

  /**
   * Returns the selected trip's name.
   *
   * @return the trip name
   */
  public String getTripName() {
    return tripName;
  }

  /**
   * Returns the selected trip's home currency.
   *
   * @return the ISO 4217 currency code
   */
  public String getHomeCurrency() {
    return homeCurrency;
  }

  /**
   * Returns the selected trip's expenses.
   *
   * @return an unmodifiable list of expenses
   */
  public List<Expense> getExpenses() {
    return expenses;
  }
}
