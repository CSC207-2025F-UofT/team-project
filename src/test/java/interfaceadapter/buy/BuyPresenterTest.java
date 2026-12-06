package interfaceadapter.buy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.Money;
import interfaceadapter.ViewNames;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.buy.BuyOutputData;
import usecase.buy.PreviewBuyOutputData;

class BuyPresenterTest {

  private final BuyViewModel viewModel = new BuyViewModel();

  private final BuyPresenter presenter = new BuyPresenter(viewModel);

  @Test
  void prepareSuccessView_filledOrder_showsConfirmationInCents() {
    // Inputs
    BuyOutputData output = new BuyOutputData("AAPL", 10, Money.of("190.00"),
        Money.of("1901.00"), Money.of("1.00"), Money.of("98099.00"));

    // Action
    presenter.prepareSuccessView(output);

    // Assertion
    assertEquals(new BuyState(null,
            new BuyConfirmation("AAPL", 10, 19_000, 100, 190_100, 9_809_900)),
        viewModel.getState());
  }

  @Test
  void prepareSuccessView_afterFailedTry_clearsTheError() {
    // Inputs
    presenter.prepareFailView("Not enough cash for this order");

    // Action
    presenter.prepareSuccessView(new BuyOutputData("AAPL", 1, Money.of("190.00"),
        Money.of("190.00"), Money.ZERO, Money.of("10.00")));

    // Assertion
    assertEquals(null, viewModel.getState().error());
  }

  @Test
  void prepareFailView_anyError_showsItAndKeepsTheForm() {
    // Action
    presenter.prepareFailView("Not enough cash for this order");

    // Assertion
    assertEquals(new BuyState("Not enough cash for this order", null), viewModel.getState());
  }

  @Test
  void preparePreviewView_pricedOrder_showsTheFeeInCents() {
    // Action
    presenter.preparePreviewView(new PreviewBuyOutputData("AAPL", 10, Money.of("190.00"),
        Money.of("4.95"), Money.of("1904.95"), Money.of("1895.05")));

    // Assertion
    assertEquals(new BuyPreview("AAPL", 10, 19_000, 495, 190_495, 189_505),
        viewModel.getState().preview());
  }

  @Test
  void prepareFailView_afterPreview_keepsThePreview() {
    // Inputs
    presenter.preparePreviewView(new PreviewBuyOutputData("AAPL", 10, Money.of("190.00"),
        Money.of("4.95"), Money.of("1904.95"), Money.of("1895.05")));

    // Action
    presenter.prepareFailView("Not enough cash for this order");

    // Assertion
    assertEquals("Not enough cash for this order", viewModel.getState().error());
    assertEquals(495, viewModel.getState().preview().commissionCents());
  }

  @Test
  void prepareNoPreviewView_afterPreview_clearsIt() {
    // Inputs
    presenter.preparePreviewView(new PreviewBuyOutputData("AAPL", 10, Money.of("190.00"),
        Money.of("4.95"), Money.of("1904.95"), Money.of("1895.05")));

    // Action
    presenter.prepareNoPreviewView();

    // Assertion
    assertEquals(null, viewModel.getState().preview());
  }

  @Test
  void prepareAlreadyProcessedView_afterSuccess_leavesTheConfirmationOnShow() {
    // Inputs
    presenter.prepareSuccessView(new BuyOutputData("AAPL", 1, Money.of("190.00"),
        Money.of("190.00"), Money.ZERO, Money.of("10.00")));
    BuyState before = viewModel.getState();
    List<String> fired = new ArrayList<>();
    viewModel.addPropertyChangeListener(e -> fired.add(e.getPropertyName()));

    // Action
    presenter.prepareAlreadyProcessedView();

    // Assertion: nothing changes and the screen isn't told to redraw
    assertSame(before, viewModel.getState());
    assertEquals(List.of(), fired);
  }

  @Test
  void setState_any_tellsListeners() {
    // Inputs
    List<String> fired = new ArrayList<>();
    viewModel.addPropertyChangeListener(e -> fired.add(e.getPropertyName()));

    // Action
    viewModel.setState(new BuyState("x", null));

    // Assertion
    assertEquals(List.of(BuyViewModel.STATE_PROPERTY), fired);
  }

  @Test
  void clearUserData_afterBuy_returnsToEmptyTicket() {
    // Inputs
    presenter.prepareFailView("Not enough cash for this order");

    // Action
    viewModel.clearUserData();

    // Assertion
    assertEquals(BuyState.EMPTY, viewModel.getState());
  }

  @Test
  void newViewModel_startsEmptyOnTradeTicket() {
    // Assertion
    assertEquals(BuyState.EMPTY, viewModel.getState());
    assertEquals(ViewNames.TRADE_TICKET, viewModel.getViewName());
  }

  @Test
  void setState_null_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> viewModel.setState(null));
  }

  @Test
  void constructor_nullViewModel_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new BuyPresenter(null));
  }
}
