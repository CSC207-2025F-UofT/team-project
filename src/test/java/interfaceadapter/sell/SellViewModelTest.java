package interfaceadapter.sell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import interfaceadapter.ViewNames;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SellViewModelTest {

  private final SellViewModel viewModel = new SellViewModel();

  @Test
  void constructor_startsEmptyOnTheTradeTicket() {
    // Assertion
    assertEquals(SellState.EMPTY, viewModel.getState());
    assertEquals(ViewNames.TRADE_TICKET, viewModel.getViewName());
  }

  @Test
  void setState_any_tellsListeners() {
    // Inputs
    List<Object> seen = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> seen.add(event.getNewValue()));
    SellState state = new SellState("error", null);

    // Action
    viewModel.setState(state);

    // Assertion
    assertEquals(List.of(state), seen);
  }

  @Test
  void clearUserData_afterSale_emptiesTheTicket() {
    // Inputs
    viewModel.setState(new SellState(null,
        new SellConfirmation("AAPL", 1, 100, 100, 0, 10, 1_000, 0)));

    // Action
    viewModel.clearUserData();

    // Assertion
    assertEquals(SellState.EMPTY, viewModel.getState());
  }

  @Test
  void clearUserData_any_sendsTheClearedSignalAfterTheEmptyState() {
    // Inputs
    List<String> seen = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> seen.add(event.getPropertyName()));

    // Action
    viewModel.clearUserData();

    // Assertion
    assertEquals(List.of(SellViewModel.STATE_PROPERTY, SellViewModel.CLEARED_PROPERTY), seen);
  }

  @Test
  void setState_empty_doesNotSendTheClearedSignal() {
    // Inputs
    List<String> seen = new ArrayList<>();
    viewModel.addPropertyChangeListener(event -> seen.add(event.getPropertyName()));

    // Action
    viewModel.setState(SellState.EMPTY);

    // Assertion
    assertEquals(List.of(SellViewModel.STATE_PROPERTY), seen);
  }

  @Test
  void setState_null_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> viewModel.setState(null));
  }
}
