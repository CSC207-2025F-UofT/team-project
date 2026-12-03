package use_case.log_expense;

import java.util.List;

/** Output data describing the selected trip and the other trips the user can switch to. */
public class LogExpenseSelectTripOutputData {

  private final String username;
  private final List<LogExpenseTripOption> tripOptions;
  private final List<String> categories;
  private final String tripId;
  private final String tripName;
  private final String homeCurrency;
  private final List<LogExpenseItem> expenses;

  /**
   * Creates output data for a trip selection.
   *
   * @param username the signed-in user the trips belong to
   * @param tripOptions every trip the user can switch to
   * @param categories the display names of the categories an expense can have
   * @param tripId the id of the selected trip
   * @param tripName the selected trip's name
   * @param homeCurrency the selected trip's home currency code
   * @param expenses the selected trip's expenses
   */
  public LogExpenseSelectTripOutputData(
      String username,
      List<LogExpenseTripOption> tripOptions,
      List<String> categories,
      String tripId,
      String tripName,
      String homeCurrency,
      List<LogExpenseItem> expenses) {
    this.username = username;
    this.tripOptions = List.copyOf(tripOptions);
    this.categories = List.copyOf(categories);
    this.tripId = tripId;
    this.tripName = tripName;
    this.homeCurrency = homeCurrency;
    this.expenses = List.copyOf(expenses);
  }

  /**
   * Returns the signed-in user the trips belong to.
   *
   * @return the username
   */
  public String getUsername() {
    return username;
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
   * Returns the display names of the categories an expense can have.
   *
   * @return an unmodifiable list of category names, in display order
   */
  public List<String> getCategories() {
    return categories;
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
  public List<LogExpenseItem> getExpenses() {
    return expenses;
  }
}
