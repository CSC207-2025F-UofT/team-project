package interface_adapter.add_expense;

import interface_adapter.add_expense.AddExpenseState.ExpenseRow;
import interface_adapter.add_expense.AddExpenseState.TripOption;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import use_case.log_expense.LogExpenseItem;
import use_case.log_expense.LogExpenseOutputBoundary;
import use_case.log_expense.LogExpenseOutputData;
import use_case.log_expense.LogExpenseSelectTripOutputData;
import use_case.log_expense.LogExpenseTripOption;

/**
 * Presenter for Use Case 3: Log an expense. Formats {@link LogExpenseOutputData} or error messages
 * into {@link AddExpenseState} and notifies {@link AddExpenseViewModel}.
 */
public class LogExpensePresenter implements LogExpenseOutputBoundary {

  private final AddExpenseViewModel addExpenseViewModel;

  /**
   * Creates a {@link LogExpensePresenter}.
   *
   * @param addExpenseViewModel the view model updated by this presenter
   */
  public LogExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
    this.addExpenseViewModel = addExpenseViewModel;
  }

  /**
   * Updates {@link AddExpenseViewModel} with the saved expense list, sets a confirmation status,
   * and signals the view to clear the form.
   *
   * @param outputData the updated trip expenses returned by {@link
   *     use_case.log_expense.LogExpenseInteractor}
   */
  @Override
  public void prepareSuccessView(LogExpenseOutputData outputData) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setExpenses(formatExpenses(outputData.getExpenses(), outputData.getHomeCurrency()));
    state.setStatusMessage("Expense saved");
    state.setError(false);
    state.setClearForm(true);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Updates {@link AddExpenseViewModel} to show the newly selected trip, its expenses, and the
   * trips available in the picker. The user's form inputs are kept.
   *
   * @param outputData the selected trip returned by {@link
   *     use_case.log_expense.LogExpenseInteractor}
   */
  @Override
  public void prepareTripSelectedView(LogExpenseSelectTripOutputData outputData) {
    final AddExpenseState state = addExpenseViewModel.getState();
    final List<TripOption> options = new ArrayList<>();
    for (LogExpenseTripOption option : outputData.getTripOptions()) {
      options.add(new TripOption(option.getId(), option.getName()));
    }
    // A different user opening the screen must not see what the previous user typed.
    final boolean differentUser = !outputData.getUsername().equals(state.getUsername());
    state.setUsername(outputData.getUsername());
    state.setTripOptions(options);
    state.setCategoryOptions(outputData.getCategories());
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setExpenses(formatExpenses(outputData.getExpenses(), outputData.getHomeCurrency()));
    state.setStatusMessage("");
    state.setError(false);
    state.setClearForm(differentUser);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Clears the screen for {@code username} and shows why no trip can be displayed, so nothing from
   * a previously shown trip is left on screen.
   *
   * @param username the signed-in user
   * @param errorMessage the reason no trip is shown
   */
  @Override
  public void prepareNoTripView(String username, String errorMessage) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setUsername(username);
    state.setTripOptions(List.of());
    state.setTripId("");
    state.setTripName("");
    state.setExpenses(List.of());
    state.setStatusMessage(errorMessage);
    state.setError(true);
    state.setClearForm(true);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Updates {@link AddExpenseViewModel} with an error message without clearing the user's form
   * inputs.
   *
   * @param errorMessage the failure reason to display
   */
  @Override
  public void prepareFailView(String errorMessage) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setStatusMessage(errorMessage);
    state.setError(true);
    state.setClearForm(false);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Converts {@link LogExpenseItem} values into {@link ExpenseRow} display rows. Foreign-currency
   * expenses include the original amount and currency in parentheses (e.g., {@code Taxi (9,000
   * JPY)}).
   *
   * @param expenses the trip's expenses
   * @param homeCurrency the trip's home currency code
   * @return formatted rows ready for display in {@link view.AddExpenseView}
   */
  public static List<ExpenseRow> formatExpenses(
      List<LogExpenseItem> expenses, String homeCurrency) {
    final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");
    final DecimalFormat wholeOrDecimal = new DecimalFormat("#,##0.##");
    final List<ExpenseRow> rows = new ArrayList<>();
    for (LogExpenseItem expense : expenses) {
      final String desc;
      if (!expense.getCurrency().equalsIgnoreCase(homeCurrency)) {
        desc =
            expense.getDescription()
                + " ("
                + wholeOrDecimal.format(expense.getAmount())
                + " "
                + expense.getCurrency()
                + ")";
      } else {
        desc = expense.getDescription();
      }
      final String homeAmount = "$" + moneyFormat.format(expense.getAmountInHomeCurrency());
      rows.add(new ExpenseRow(desc, expense.getPayerUsername(), homeAmount));
    }
    return rows;
  }
}
