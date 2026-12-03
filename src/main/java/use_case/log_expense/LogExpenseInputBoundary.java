package use_case.log_expense;

/**
 * Input boundary for Use Case 3: Log an expense. Implemented by {@link LogExpenseInteractor} and
 * invoked by {@link interface_adapter.add_expense.LogExpenseController}.
 */
public interface LogExpenseInputBoundary {

  /**
   * Validates the submitted expense, converts foreign currency amounts into the trip's home
   * currency, persists the expense, and notifies the output boundary.
   *
   * @param inputData the {@link LogExpenseInputData} containing the user's expense fields
   */
  void execute(LogExpenseInputData inputData);

  /**
   * Opens the Log Expense screen for a user. Chooses the currently open trip if the user is a
   * member of it, otherwise the user's first trip. A user with no trips is told to create one.
   *
   * @param username the signed-in user
   */
  void open(String username);

  /**
   * Switches the trip that expenses are logged against. The user must be a member of the trip. A
   * blank trip id chooses a trip the same way {@link #open(String)} does.
   *
   * @param inputData the signed-in user and the trip to switch to
   */
  void selectTrip(LogExpenseSelectTripInputData inputData);
}
