package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.ViewNames;
import interfaceadapter.buy.BuyConfirmation;
import interfaceadapter.buy.BuyController;
import interfaceadapter.buy.BuyPreview;
import interfaceadapter.buy.BuyState;
import interfaceadapter.buy.BuyViewModel;
import interfaceadapter.buy.PreviewBuyController;
import interfaceadapter.navigation.NavigationController;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.buy.BuyInputData;
import usecase.buy.PreviewBuyInputData;

class TradeTicketViewTest {

  private BuyViewModel viewModel;
  private ViewManagerModel viewManagerModel;
  private TradeTicketView view;
  private List<BuyInputData> sent;

  @BeforeEach
  void setUp() {
    viewModel = new BuyViewModel();
    viewManagerModel = new ViewManagerModel();
    view = new TradeTicketView(viewModel, new NavigationController(viewManagerModel));
    sent = Collections.synchronizedList(new ArrayList<>());
    view.setBuyController(new BuyController(sent::add));
  }

  // ---- Sending ----

  @Test
  void buy_typedValues_sendsThemWithTheOrderId() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");
    String orderId = view.currentOrderId();

    // Action
    clickBuy();

    // Assertion
    assertEquals(List.of(new BuyInputData(orderId, "AAPL", 10)), sent);
  }

  @Test
  void buy_clickedTwiceWithoutChanges_sendsTheSameOrderIdBothTimes() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");

    // Action
    clickBuy();
    clickBuy();

    // Assertion: the use case sees the repeat and buys only once
    assertEquals(2, sent.size());
    assertEquals(sent.get(0).orderId(), sent.get(1).orderId());
  }

  @Test
  void buy_sharesChangedBetweenClicks_sendsNewOrderId() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");
    clickBuy();

    // Action
    view.sharesField.setText("5");
    clickBuy();

    // Assertion
    assertNotEquals(sent.get(0).orderId(), sent.get(1).orderId());
  }

  @Test
  void open_afterBuy_givesNewOrderIdAndClearsShares() {
    // Inputs
    view.sharesField.setText("10");
    String before = view.currentOrderId();

    // Action
    view.open();

    // Assertion
    assertNotEquals(before, view.currentOrderId());
    assertEquals("", view.sharesField.getText());
    assertEquals(BuyState.EMPTY, viewModel.getState());
  }

  @Test
  void setTicker_any_fillsInTheStockAndKeepsItOnOpen() {
    // Action
    view.setTicker("MSFT");
    view.open();

    // Assertion
    assertEquals("MSFT", view.tickerField.getText());
  }

  // ---- The ticket's own quick check ----

  @Test
  void buy_blankTicker_showsErrorAndSendsNothing() throws Exception {
    // Inputs
    view.sharesField.setText("10");

    // Action
    onSwingThread(view.buyButton::doClick);

    // Assertion
    assertEquals("! " + TradeTicketView.MISSING_TICKER, view.errorLabel.getText());
    assertEquals(List.of(), sent);
  }

  @Test
  void buy_sharesNotWholeNumber_showsErrorAndSendsNothing() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");

    for (String shares : List.of("", "0", "-2", "2.5", "abc")) {
      view.sharesField.setText(shares);

      // Action
      onSwingThread(view.buyButton::doClick);

      // Assertion
      assertEquals("! " + TradeTicketView.INVALID_SHARES, view.errorLabel.getText(), shares);
    }
    assertEquals(List.of(), sent);
  }

  @Test
  void buy_failsUnexpectedly_saysSoAndRetriesWithTheSameOrderId() throws Exception {
    // Inputs
    view.setBuyController(new BuyController(input -> {
      sent.add(input);
      throw new IllegalArgumentException("database failed");
    }));
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");

    // Action
    clickBuyThatFails();
    String shownError = view.errorLabel.getText();
    clickBuyThatFails();

    // Assertion
    assertEquals("! " + TradeTicketView.UNEXPECTED_ERROR, shownError);
    assertEquals(sent.get(0).orderId(), sent.get(1).orderId());
  }

  // ---- Showing the outcome ----

  @Test
  void state_error_showsItUnderTheForm() throws Exception {
    // Action
    viewModel.setState(new BuyState("Not enough cash for this order", null));
    flushSwingThread();

    // Assertion
    assertEquals("! Not enough cash for this order", view.errorLabel.getText());
  }

  @Test
  void state_confirmation_showsTheFormattedNumbers() throws Exception {
    // Action
    viewModel.setState(new BuyState(null,
        new BuyConfirmation("AAPL", 10, 19_000, 0, 190_000, 9_810_000)));
    flushSwingThread();

    // Assertion
    assertEquals("Bought 10 AAPL at the market price.", view.boughtLabel.getText());
    assertEquals("$190.00", view.priceValue.getText());
    assertEquals("$0.00", view.commissionValue.getText());
    assertEquals("$1,900.00", view.totalCostValue.getText());
    assertEquals("$98,100.00", view.cashAfterValue.getText());
  }

  @Test
  void done_onSuccessScreen_goesBackToTheStock() throws Exception {
    // Action
    onSwingThread(view.doneButton::doClick);

    // Assertion
    assertEquals(ViewNames.STOCK_DETAIL, viewManagerModel.getState());
  }

  @Test
  void buy_noControllerYet_sendsNothing() throws Exception {
    // Inputs
    TradeTicketView unwired =
        new TradeTicketView(viewModel, new NavigationController(viewManagerModel));
    unwired.tickerField.setText("AAPL");
    unwired.sharesField.setText("10");

    // Action / Assertion
    onSwingThread(unwired.buyButton::doClick);
    assertFalse(unwired.errorLabel.getText().startsWith("!"));
  }

  // ---- Fee preview ----

  @Test
  void preview_beforeBuying_showsTheFeeAndEstimatedTotal() throws Exception {
    // Inputs: a preview use case that prices every order at $190.00 with a $4.95 fee
    List<PreviewBuyInputData> previewed = Collections.synchronizedList(new ArrayList<>());
    view.setPreviewController(new PreviewBuyController(input -> {
      previewed.add(input);
      viewModel.setState(new BuyState(null, null, new BuyPreview(
          "AAPL", input.amount(), 19_000, 495, 19_000 * input.amount() + 495,
          19_000 * input.amount() - 495)));
    }));
    onSwingThread(() -> {
      view.tickerField.setText("AAPL");
      view.sharesField.setText("10");
    });

    // Action
    onSwingThread(view::requestPreview);
    view.lastPreview.get(5, TimeUnit.SECONDS);
    flushSwingThread();

    // Assertion: shown on the form, with nothing sent to the buy use case
    assertEquals(List.of(new PreviewBuyInputData("AAPL", 10)), previewed);
    assertEquals("$190.00", view.estimatedPriceValue.getText());
    assertEquals("$4.95", view.estimatedCommissionValue.getText());
    assertEquals("$1,904.95", view.estimatedTotalValue.getText());
    assertEquals(List.of(), sent);
  }

  @Test
  void preview_onTheSellSide_showsTheProceedsAfterTheFee() throws Exception {
    // Inputs: 10 AAPL priced at $190.00 with a $4.95 fee
    onSwingThread(() -> {
      view.tickerField.setText("AAPL");
      view.sharesField.setText("10");
    });
    viewModel.setState(new BuyState(null, null, new BuyPreview("AAPL", 10, 19_000, 495,
        190_495, 189_505)));
    flushSwingThread();

    // Action
    onSwingThread(() -> view.setSelling(true));

    // Assertion: $1,900.00 less the fee
    assertEquals("Estimated proceeds", view.estimatedTotalLabel.getText());
    assertEquals("$4.95", view.estimatedCommissionValue.getText());
    assertEquals("$1,895.05", view.estimatedTotalValue.getText());

    // Action: back to Buy
    onSwingThread(() -> view.setSelling(false));

    // Assertion: $1,900.00 plus the fee
    assertEquals("Estimated total", view.estimatedTotalLabel.getText());
    assertEquals("$1,904.95", view.estimatedTotalValue.getText());
  }

  @Test
  void preview_forAnOrderSinceChanged_isHidden() throws Exception {
    // Inputs
    onSwingThread(() -> {
      view.tickerField.setText("AAPL");
      view.sharesField.setText("10");
    });
    viewModel.setState(new BuyState(null, null, new BuyPreview("AAPL", 10, 19_000, 495,
        190_495, 189_505)));
    flushSwingThread();

    // Action
    onSwingThread(() -> view.sharesField.setText("11"));

    // Assertion
    assertEquals(TradeTicketView.NO_ESTIMATE, view.estimatedCommissionValue.getText());
  }

  @Test
  void constructor_nullArgument_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new TradeTicketView(null,
        new NavigationController(viewManagerModel)));
    assertThrows(NullPointerException.class, () -> new TradeTicketView(viewModel, null));
  }

  // ---- Helpers ----

  @Test
  void enterInSharesField_buys() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");
    String orderId = view.currentOrderId();

    // Action
    onSwingThread(view.sharesField::postActionEvent);
    view.lastAttempt.get(5, TimeUnit.SECONDS);

    // Assertion
    assertEquals(List.of(new BuyInputData(orderId, "AAPL", 10)), sent);
  }

  @Test
  void enterWhileAnOrderIsSent_sendsNothingMore() throws Exception {
    // Inputs: the Buy button is off while an order is being sent
    view.tickerField.setText("AAPL");
    view.sharesField.setText("10");
    onSwingThread(() -> view.buyButton.setEnabled(false));

    // Action
    onSwingThread(view.tickerField::postActionEvent);

    // Assertion
    assertEquals(List.of(), sent);
  }

  /** Clicks "Buy" and waits for the background buy to finish. */
  private void clickBuy() throws Exception {
    onSwingThread(view.buyButton::doClick);
    view.lastAttempt.get(5, TimeUnit.SECONDS);
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (!view.buyButton.isEnabled() && System.nanoTime() < deadline) {
      Thread.sleep(10);
    }
    flushSwingThread();
  }

  /** Clicks "Buy" when the use case throws, and waits for the button to come back. */
  private void clickBuyThatFails() throws Exception {
    onSwingThread(view.buyButton::doClick);
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (!view.buyButton.isEnabled() && System.nanoTime() < deadline) {
      Thread.sleep(10);
    }
    flushSwingThread();
  }

  private static void onSwingThread(Runnable action) throws Exception {
    SwingUtilities.invokeAndWait(action);
  }

  private static void flushSwingThread() throws Exception {
    SwingUtilities.invokeAndWait(() -> { });
  }
}
