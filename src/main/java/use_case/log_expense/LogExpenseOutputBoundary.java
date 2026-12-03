package use_case.log_expense;

/**
 * Output boundary for Use Case 3: Log an expense. Implemented by {@link
 * interface_adapter.add_expense.LogExpensePresenter}.
 */
public interface LogExpenseOutputBoundary {

  /**
   * Prepares the view model when the expense has been validated, converted, and saved.
   *
   * @param outputData the {@link LogExpenseOutputData} containing the updated expense list
   */
  void prepareSuccessView(LogExpenseOutputData outputData);

  /**
   * Prepares the view model when validation or exchange rate lookup fails.
   *
   * @param errorMessage a user-facing message explaining why nothing was recorded
   */
  void prepareFailView(String errorMessage);

  /**
   * Prepares the view model after the user switches to a different trip.
   *
   * @param outputData the selected trip, its expenses, and the trips the user can switch to
   */
  void prepareTripSelectedView(LogExpenseSelectTripOutputData outputData);

  /**
   * Prepares an empty Log Expense screen when it is opened but no trip can be shown, for example
   * because the user has no trips yet.
   *
   * @param username the signed-in user, or blank if nobody is signed in
   * @param errorMessage a user-facing message explaining why no trip is shown
   */
  void prepareNoTripView(String username, String errorMessage);
}
