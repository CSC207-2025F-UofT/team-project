package interface_adapter.add_expense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.log_expense.LogExpenseItem;
import use_case.log_expense.LogExpenseOutputData;
import use_case.log_expense.LogExpenseSelectTripOutputData;
import use_case.log_expense.LogExpenseTripOption;

class LogExpensePresenterTest {

  private AddExpenseViewModel viewModel;
  private LogExpensePresenter presenter;
  private int notifications;

  @BeforeEach
  void setUp() {
    viewModel = new AddExpenseViewModel();
    viewModel.addListener(() -> notifications++);
    presenter = new LogExpensePresenter(viewModel);
  }

  @Test
  void tripSelectedFillsStateTest() {
    presenter.prepareTripSelectedView(
        new LogExpenseSelectTripOutputData(
            "jadyn",
            List.of(new LogExpenseTripOption("t1", "Tokyo")),
            List.of("Flight", "Food"),
            "t1",
            "Tokyo",
            "CAD",
            List.of(new LogExpenseItem("Taxi", "tamima", 9000, "JPY", 80.56, "Transport"))));

    final AddExpenseState state = viewModel.getState();
    assertEquals("jadyn", state.getUsername());
    assertEquals("t1", state.getTripOptions().get(0).getId());
    assertEquals("Tokyo", state.getTripOptions().get(0).toString());
    assertEquals(List.of("Flight", "Food"), state.getCategoryOptions());
    assertEquals("Tokyo", state.getTripName());
    assertEquals("Taxi (9,000 JPY)", state.getExpenses().get(0).getDescription());
    assertEquals("$80.56", state.getExpenses().get(0).getAmountInHomeCurrency());
    assertFalse(state.isError());
    assertEquals(1, notifications);
  }

  @Test
  void successShowsHomeCurrencyExpenseWithoutOriginalAmountTest() {
    presenter.prepareSuccessView(
        new LogExpenseOutputData(
            "t1",
            "Tokyo",
            "CAD",
            List.of(new LogExpenseItem("Flight", "jadyn", 1250, "CAD", 1250, "Flight"))));

    final AddExpenseState state = viewModel.getState();
    assertEquals("Flight", state.getExpenses().get(0).getDescription());
    assertEquals("jadyn", state.getExpenses().get(0).getPayer());
    assertEquals("$1,250.00", state.getExpenses().get(0).getAmountInHomeCurrency());
    assertEquals("Expense saved", state.getStatusMessage());
    assertTrue(state.isClearForm());
  }

  @Test
  void noTripClearsPreviousTripTest() {
    presenter.prepareSuccessView(
        new LogExpenseOutputData(
            "t1", "Tokyo", "CAD", List.of(new LogExpenseItem("A", "b", 1, "CAD", 1, "Food"))));
    presenter.prepareNoTripView("stranger", "No trip found. Create a trip first.");

    final AddExpenseState state = viewModel.getState();
    assertEquals("stranger", state.getUsername());
    assertEquals("", state.getTripId());
    assertEquals("", state.getTripName());
    assertTrue(state.getExpenses().isEmpty());
    assertTrue(state.getTripOptions().isEmpty());
    assertEquals("No trip found. Create a trip first.", state.getStatusMessage());
    assertTrue(state.isError());
    assertTrue(state.isClearForm());
  }

  @Test
  void switchingUserClearsFormButSwitchingTripDoesNotTest() {
    presenter.prepareTripSelectedView(tripView("jadyn", "t1"));
    presenter.prepareTripSelectedView(tripView("jadyn", "t2"));
    assertFalse(viewModel.getState().isClearForm());

    presenter.prepareTripSelectedView(tripView("emily", "t1"));
    assertTrue(viewModel.getState().isClearForm());
  }

  private static LogExpenseSelectTripOutputData tripView(String username, String tripId) {
    return new LogExpenseSelectTripOutputData(
        username,
        List.of(new LogExpenseTripOption(tripId, "Trip")),
        List.of("Food"),
        tripId,
        "Trip",
        "CAD",
        List.of());
  }

  @Test
  void failKeepsFormTest() {
    presenter.prepareFailView("Amount must be a number.");

    final AddExpenseState state = viewModel.getState();
    assertEquals("Amount must be a number.", state.getStatusMessage());
    assertTrue(state.isError());
    assertFalse(state.isClearForm());
  }
}
