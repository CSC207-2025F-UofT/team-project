package interfaceadapter.sell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.Money;
import org.junit.jupiter.api.Test;
import usecase.sell.SellOutputData;

class SellPresenterTest {

  private final SellViewModel viewModel = new SellViewModel();

  private final SellPresenter presenter = new SellPresenter(viewModel);

  @Test
  void prepareSuccessView_gain_showsConfirmationInCents() {
    // Inputs
    SellOutputData output = new SellOutputData("AAPL", 5, Money.of("170.00"),
        Money.of("850.00"), Money.of("1.00"), Money.of("750.00"), Money.of("100.00"),
        Money.of("9348.00"), 5);

    // Action
    presenter.prepareSuccessView(output);

    // Assertion
    assertEquals(new SellState(null,
            new SellConfirmation("AAPL", 5, 17_000, 85_000, 100, 10_000, 934_800, 5)),
        viewModel.getState());
  }

  @Test
  void prepareSuccessView_loss_keepsTheMinusSign() {
    // Inputs
    SellOutputData output = new SellOutputData("AAPL", 5, Money.of("140.00"),
        Money.of("700.00"), Money.ZERO, Money.of("750.00"), Money.of("-50.00"),
        Money.of("9200.00"), 0);

    // Action
    presenter.prepareSuccessView(output);

    // Assertion
    assertEquals(-5_000, viewModel.getState().confirmation().realizedGainCents());
    assertEquals(0, viewModel.getState().confirmation().sharesLeft());
  }

  @Test
  void prepareFailView_anyError_showsItAndKeepsTheForm() {
    // Action
    presenter.prepareFailView("You only own 5 shares of AAPL");

    // Assertion
    assertEquals(new SellState("You only own 5 shares of AAPL", null), viewModel.getState());
  }

  @Test
  void prepareAlreadyProcessedView_afterSuccess_leavesTheConfirmationOnShow() {
    // Inputs
    presenter.prepareSuccessView(new SellOutputData("AAPL", 1, Money.of("170.00"),
        Money.of("170.00"), Money.ZERO, Money.of("150.00"), Money.of("20.00"),
        Money.of("10.00"), 0));
    SellState before = viewModel.getState();

    // Action
    presenter.prepareAlreadyProcessedView();

    // Assertion
    assertSame(before, viewModel.getState());
    assertNull(viewModel.getState().error());
  }

  @Test
  void constructor_nullViewModel_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new SellPresenter(null));
  }
}
