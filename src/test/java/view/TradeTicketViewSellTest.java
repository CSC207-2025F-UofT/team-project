package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.ViewNames;
import interfaceadapter.buy.BuyController;
import interfaceadapter.buy.BuyViewModel;
import interfaceadapter.navigation.NavigationController;
import interfaceadapter.sell.SellConfirmation;
import interfaceadapter.sell.SellController;
import interfaceadapter.sell.SellState;
import interfaceadapter.sell.SellViewModel;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.buy.BuyInputData;
import usecase.sell.SellInputData;
import view.ui.Formatters;

/** Tests for the Sell side of {@link TradeTicketView} (SCRUM-34). */
class TradeTicketViewSellTest {

  private SellViewModel sellViewModel;
  private ViewManagerModel viewManagerModel;
  private TradeTicketView view;
  private List<SellInputData> sold;
  private List<BuyInputData> bought;

  @BeforeEach
  void setUp() throws Exception {
    sellViewModel = new SellViewModel();
    viewManagerModel = new ViewManagerModel();
    view = new TradeTicketView(new BuyViewModel(), sellViewModel,
        new NavigationController(viewManagerModel));
    sold = Collections.synchronizedList(new ArrayList<>());
    bought = Collections.synchronizedList(new ArrayList<>());
    view.setSellController(new SellController(sold::add));
    view.setBuyController(new BuyController(bought::add));
    onSwingThread(view.sellToggle::doClick);
  }

  // ---- The toggle ----

  @Test
  void sellToggle_clicked_switchesTheTicketToSelling() {
    // Assertion
    assertTrue(view.isSelling());
    assertEquals("Sell shares", view.titleLabel.getText());
  }

  @Test
  void toggle_switched_givesNewOrderIdAndClearsTheError() throws Exception {
    // Inputs
    view.errorLabel.setText("! something");
    final String before = view.currentOrderId();

    // Action
    onSwingThread(view.buyToggle::doClick);

    // Assertion
    assertFalse(view.isSelling());
    assertEquals("Buy shares", view.titleLabel.getText());
    assertNotEquals(before, view.currentOrderId());
    assertEquals(" ", view.errorLabel.getText());
  }

  @Test
  void open_onSellSide_staysOnSellAndEmptiesTheSellState() throws Exception {
    // Inputs
    sellViewModel.setState(new SellState("error", null));

    // Action
    view.open();

    // Assertion
    assertTrue(view.isSelling());
    assertEquals(SellState.EMPTY, sellViewModel.getState());
  }

  @Test
  void logout_onSellSide_goesBackToBuyAndEmptiesTheFields() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("3");

    // Action
    sellViewModel.clearUserData();
    flushSwingThread();

    // Assertion
    assertFalse(view.isSelling());
    assertEquals("Buy shares", view.titleLabel.getText());
    assertTrue(view.buyToggle.isSelected());
    assertEquals("", view.tickerField.getText());
    assertEquals("", view.sharesField.getText());
  }

  @Test
  void emptySellState_withoutLogout_staysOnSell() throws Exception {
    // Action: an ordinary empty state, as when the ticket opens
    sellViewModel.setState(SellState.EMPTY);
    flushSwingThread();

    // Assertion
    assertTrue(view.isSelling());
  }

  @Test
  void setSelling_falseAfterSale_putsTheTicketOnBuy() throws Exception {
    // Inputs: a sale was shown
    sellViewModel.setState(new SellState(null,
        new SellConfirmation("AAPL", 1, 100, 100, 0, 0, 1_000, 0)));
    flushSwingThread();

    // Action: what the Buy link does before opening the ticket
    onSwingThread(() -> view.setSelling(false));
    view.open();

    // Assertion
    assertFalse(view.isSelling());
    assertTrue(view.buyToggle.isSelected());
  }

  // ---- Sending ----

  @Test
  void sell_typedValues_sendsThemWithTheOrderIdToSellOnly() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("3");
    String orderId = view.currentOrderId();

    // Action
    clickSell();

    // Assertion
    assertEquals(List.of(new SellInputData(orderId, "AAPL", 3)), sold);
    assertEquals(List.of(), bought);
  }

  @Test
  void sell_clickedTwiceWithoutChanges_sendsTheSameOrderIdBothTimes() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");
    view.sharesField.setText("3");

    // Action
    clickSell();
    clickSell();

    // Assertion
    assertEquals(sold.get(0).orderId(), sold.get(1).orderId());
  }

  @Test
  void sell_refusedThenClickedAgain_sendsNewOrderIdAndShowsTheErrorEachTime()
      throws Exception {
    // Inputs: every sell is refused, the way the use case refuses selling too many shares
    view.setSellController(new SellController(input -> {
      sold.add(input);
      sellViewModel.setState(new SellState("You only own 5 shares of AAPL", null));
    }));
    view.tickerField.setText("AAPL");
    view.sharesField.setText("6");

    // Action and assertion: the error shows after every click
    for (int click = 0; click < 3; click++) {
      clickSell();
      assertEquals("! You only own 5 shares of AAPL", view.errorLabel.getText());
    }

    // The refused order used up its id, so each click sends a new one
    assertEquals(3, sold.stream().map(SellInputData::orderId).distinct().count());
  }

  @Test
  void sell_blankTicker_showsErrorAndSendsNothing() throws Exception {
    // Inputs
    view.sharesField.setText("3");

    // Action
    onSwingThread(view.sellButton::doClick);

    // Assertion
    assertEquals("! " + TradeTicketView.MISSING_TICKER_TO_SELL, view.errorLabel.getText());
    assertEquals(List.of(), sold);
  }

  @Test
  void sell_sharesNotWholeNumber_showsErrorAndSendsNothing() throws Exception {
    // Inputs
    view.tickerField.setText("AAPL");

    for (String shares : List.of("", "0", "-2", "2.5", "abc")) {
      view.sharesField.setText(shares);

      // Action
      onSwingThread(view.sellButton::doClick);

      // Assertion
      assertEquals("! " + TradeTicketView.INVALID_SHARES, view.errorLabel.getText(), shares);
    }
    assertEquals(List.of(), sold);
  }

  @Test
  void sell_failsUnexpectedly_saysSo() throws Exception {
    // Inputs
    view.setSellController(new SellController(input -> {
      throw new IllegalArgumentException("database failed");
    }));
    view.tickerField.setText("AAPL");
    view.sharesField.setText("3");

    // Action
    onSwingThread(view.sellButton::doClick);
    waitForSellButton();

    // Assertion
    assertEquals("! " + TradeTicketView.UNEXPECTED_ERROR, view.errorLabel.getText());
  }

  @Test
  void sell_noControllerYet_sendsNothing() throws Exception {
    // Inputs
    TradeTicketView unwired = new TradeTicketView(new BuyViewModel(), new SellViewModel(),
        new NavigationController(viewManagerModel));
    unwired.setSelling(true);
    unwired.tickerField.setText("AAPL");
    unwired.sharesField.setText("3");

    // Action / Assertion
    onSwingThread(unwired.sellButton::doClick);
    assertFalse(unwired.errorLabel.getText().startsWith("!"));
  }

  // ---- Showing the outcome ----

  @Test
  void state_error_showsItUnderTheForm() throws Exception {
    // Action
    sellViewModel.setState(new SellState("You only own 5 shares of AAPL", null));
    flushSwingThread();

    // Assertion
    assertEquals("! You only own 5 shares of AAPL", view.errorLabel.getText());
  }

  @Test
  void state_gain_showsTheFormattedNumbersInGreen() throws Exception {
    // Action
    sellViewModel.setState(new SellState(null,
        new SellConfirmation("AAPL", 5, 17_000, 85_000, 100, 10_000, 934_800, 5)));
    flushSwingThread();

    // Assertion
    assertEquals("Sold 5 AAPL at the market price.", view.soldLabel.getText());
    assertEquals("$170.00", view.sellPriceValue.getText());
    assertEquals("$850.00", view.proceedsValue.getText());
    assertEquals("$1.00", view.sellCommissionValue.getText());
    assertEquals("Realized gain", view.gainTitle.getText());
    assertEquals("+$100.00", view.gainValue.getText());
    assertEquals(Theme.UP, view.gainValue.getForeground());
    assertEquals("$9,348.00", view.sellCashAfterValue.getText());
    assertEquals("5", view.sharesLeftValue.getText());
  }

  @Test
  void state_loss_showsItAsLossInRed() throws Exception {
    // Action
    sellViewModel.setState(new SellState(null,
        new SellConfirmation("AAPL", 5, 14_000, 70_000, 0, -5_000, 920_000, 0)));
    flushSwingThread();

    // Assertion
    assertEquals("Realized loss", view.gainTitle.getText());
    assertEquals(Formatters.MINUS + "$50.00", view.gainValue.getText());
    assertEquals(Theme.DOWN, view.gainValue.getForeground());
    assertEquals("0", view.sharesLeftValue.getText());
  }

  @Test
  void done_onSellSuccessScreen_goesBackToTheStock() throws Exception {
    // Action
    onSwingThread(view.sellDoneButton::doClick);

    // Assertion
    assertEquals(ViewNames.STOCK_DETAIL, viewManagerModel.getState());
  }

  @Test
  void constructor_nullSellViewModel_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new TradeTicketView(new BuyViewModel(),
        null, new NavigationController(viewManagerModel)));
  }

  // ---- Helpers ----

  /** Clicks "Sell" and waits for the background sell to finish. */
  @Test
  void enterInSharesFieldOnSellSide_sells() throws Exception {
    // Inputs
    onSwingThread(() -> view.setSelling(true));
    view.tickerField.setText("AAPL");
    view.sharesField.setText("3");
    String orderId = view.currentOrderId();

    // Action
    onSwingThread(view.sharesField::postActionEvent);
    view.lastAttempt.get(5, TimeUnit.SECONDS);

    // Assertion
    assertEquals(List.of(new SellInputData(orderId, "AAPL", 3)), sold);
    assertEquals(List.of(), bought);
  }

  @Test
  void arrowKeysOnTheToggle_switchBetweenBuyAndSell() throws Exception {
    // Action: the ticket starts on Sell; Left picks Buy
    onSwingThread(() -> Keys.press(view.sellToggle, JComponent.WHEN_FOCUSED,
        KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0)));

    // Assertion
    assertFalse(view.isSelling());
    assertEquals("Buy shares", view.titleLabel.getText());

    // Action: Right picks Sell again
    onSwingThread(() -> Keys.press(view.buyToggle, JComponent.WHEN_FOCUSED,
        KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0)));

    // Assertion
    assertTrue(view.isSelling());
  }

  private void clickSell() throws Exception {
    onSwingThread(view.sellButton::doClick);
    view.lastAttempt.get(5, TimeUnit.SECONDS);
    waitForSellButton();
  }

  private void waitForSellButton() throws Exception {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    while (!view.sellButton.isEnabled() && System.nanoTime() < deadline) {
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
