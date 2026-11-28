package view;

import interfaceadapter.ViewNames;
import interfaceadapter.buy.BuyConfirmation;
import interfaceadapter.buy.BuyController;
import interfaceadapter.buy.BuyState;
import interfaceadapter.buy.BuyViewModel;
import interfaceadapter.navigation.NavigationController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.Objects;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import view.ui.Formatters;

/**
 * The trade ticket for buying shares at the market price (wireframe 05, US-05). It shows a
 * form until a buy is filled, then a success screen in its place.
 *
 * <p>The ticket gives each order a random id when it opens and whenever the ticker or the
 * number of shares changes. Every click on "Buy" sends that same id until then, so a double
 * click can't buy twice: the use case sees the id again and buys nothing. The button is also
 * disabled while a buy is running, but that's only a convenience; the id is the guarantee.
 */
public class TradeTicketView extends JPanel {

  /** Shown by the ticket's own quick check when no stock was entered. */
  static final String MISSING_TICKER = "Choose a stock to buy";

  /** Shown by the ticket's own quick check when the shares aren't a whole number above 0. */
  static final String INVALID_SHARES = "Enter a whole number of shares greater than zero";

  private static final String FORM_CARD = "form";
  private static final String SUCCESS_CARD = "success";

  final JTextField tickerField = Theme.textField();
  final JTextField sharesField = Theme.textField();
  final JButton buyButton = Theme.primaryButton("Buy");
  final JLabel errorLabel = Theme.label(" ", 13, false, Theme.DOWN);

  final JLabel boughtLabel = Theme.h2(" ");
  final JLabel commissionLabel = Theme.body(" ");
  final JLabel totalCostLabel = Theme.body(" ");
  final JLabel cashAfterLabel = Theme.body(" ");
  final JButton doneButton = Theme.primaryButton("Done");

  /** The latest background buy, so tests can wait for it. */
  SwingWorker<Void, Void> lastAttempt;

  private final CardLayout cards = new CardLayout();
  private final JPanel body = new JPanel(cards);

  /** The trade ticket's state, set by the buy presenter. */
  private final BuyViewModel buyViewModel;

  /** Where "Buy" clicks are sent; set by the app after the use case is built. */
  private BuyController buyController;

  /** The current order's id, sent with every click until the order changes. */
  private String orderId = newOrderId();

  /**
   * Builds the ticket and starts listening to its view model.
   *
   * @param buyViewModel the trade ticket's view model
   * @param navigation used by "Done" to go back to the stock
   * @throws NullPointerException if either argument is null
   */
  public TradeTicketView(BuyViewModel buyViewModel, NavigationController navigation) {
    super(new BorderLayout());
    this.buyViewModel = Objects.requireNonNull(buyViewModel, "buyViewModel");
    Objects.requireNonNull(navigation, "navigation");
    setBackground(Theme.BACKGROUND);
    setBorder(BorderFactory.createEmptyBorder(48, 40, 24, 40));

    body.setOpaque(false);
    body.add(form(), FORM_CARD);
    body.add(successScreen(), SUCCESS_CARD);
    add(body, BorderLayout.NORTH);

    // A changed order is a new order, so it gets a new id (decision 8).
    DocumentListener orderChanged = new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        orderId = newOrderId();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        orderId = newOrderId();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        orderId = newOrderId();
      }
    };
    tickerField.getDocument().addDocumentListener(orderChanged);
    sharesField.getDocument().addDocumentListener(orderChanged);

    buyButton.addActionListener(e -> buy());
    doneButton.addActionListener(e -> navigation.navigateTo(ViewNames.STOCK_DETAIL));

    buyViewModel.addPropertyChangeListener(event -> {
      if (BuyViewModel.STATE_PROPERTY.equals(event.getPropertyName())) {
        onSwingThread(() -> showState((BuyState) event.getNewValue()));
      }
    });
    showState(buyViewModel.getState());
  }

  /**
   * Sets where "Buy" clicks are sent. The app calls this once, after building the buy use
   * case.
   *
   * @param buyController the controller to call
   */
  public void setBuyController(BuyController buyController) {
    this.buyController = buyController;
  }

  /**
   * Gets the ticket ready for a new order: a new order id, no shares, no error, and the form
   * on show. The ticker is kept, so the stock screen can fill it in before opening the ticket.
   */
  public void open() {
    sharesField.setText("");
    orderId = newOrderId();
    buyViewModel.setState(BuyState.EMPTY);
  }

  /**
   * Fills in the stock to buy, for the stock screen's "Buy" button.
   *
   * @param ticker the stock's ticker, such as {@code AAPL}
   */
  public void setTicker(String ticker) {
    tickerField.setText(ticker);
  }

  /**
   * Returns the order id the next click will send.
   *
   * @return the current order id
   */
  String currentOrderId() {
    return orderId;
  }

  // ---- Layout ----

  private JComponent form() {
    JPanel form = column();
    form.add(Theme.h1("Buy shares"));
    form.add(Box.createVerticalStrut(4));
    form.add(Theme.small("Buys at the market price."));
    form.add(Box.createVerticalStrut(24));
    form.add(field("Stock", tickerField));
    form.add(Box.createVerticalStrut(16));
    form.add(field("Shares", sharesField));
    form.add(Box.createVerticalStrut(20));
    form.add(buyButton);
    form.add(Box.createVerticalStrut(8));
    form.add(errorLabel);
    form.add(Box.createVerticalStrut(8));
    form.add(Theme.footnote("Buy is disabled while an order is sent, so it's never sent twice."));
    return form;
  }

  private JComponent successScreen() {
    JPanel screen = column();
    screen.add(Theme.h1("Order filled"));
    screen.add(Box.createVerticalStrut(16));
    screen.add(boughtLabel);
    screen.add(Box.createVerticalStrut(12));
    screen.add(commissionLabel);
    screen.add(totalCostLabel);
    screen.add(cashAfterLabel);
    screen.add(Box.createVerticalStrut(24));
    screen.add(doneButton);
    return screen;
  }

  private static JComponent field(String label, JTextField input) {
    JPanel row = column();
    row.add(Theme.small(label));
    row.add(Box.createVerticalStrut(4));
    input.setMaximumSize(new Dimension(320, 40));
    input.setAlignmentX(Component.LEFT_ALIGNMENT);
    row.add(input);
    return row;
  }

  private static JPanel column() {
    JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
    column.setOpaque(false);
    column.setAlignmentX(Component.LEFT_ALIGNMENT);
    return column;
  }

  // ---- Behaviour ----

  /**
   * Does the quick, non-authoritative check, then sends the order in the background. The use
   * case checks everything again (decision 14).
   */
  private void buy() {
    String ticker = tickerField.getText().strip();
    if (ticker.isEmpty()) {
      errorLabel.setText("! " + MISSING_TICKER);
      return;
    }
    long shares = parseShares(sharesField.getText());
    if (shares <= 0) {
      errorLabel.setText("! " + INVALID_SHARES);
      return;
    }
    if (buyController == null) {
      return;
    }
    errorLabel.setText(" ");
    String id = orderId;
    BuyController controller = buyController;
    buyButton.setEnabled(false);
    lastAttempt = new SwingWorker<>() {
      @Override
      protected Void doInBackground() {
        controller.execute(id, ticker, shares);
        return null;
      }

      @Override
      protected void done() {
        buyButton.setEnabled(true);
      }
    };
    lastAttempt.execute();
  }

  /**
   * Shows the form with any error, or the success screen once the order is filled.
   *
   * @param state the ticket's state
   */
  private void showState(BuyState state) {
    BuyConfirmation confirmation = state.confirmation();
    if (confirmation == null) {
      errorLabel.setText(state.error() == null ? " " : "! " + state.error());
      cards.show(body, FORM_CARD);
      return;
    }
    boughtLabel.setText("Bought " + confirmation.shares() + " " + confirmation.ticker() + " at "
        + Formatters.money(confirmation.pricePerShareCents()));
    commissionLabel.setText("Commission: " + Formatters.money(confirmation.commissionCents()));
    totalCostLabel.setText("Total cost: " + Formatters.money(confirmation.totalCostCents()));
    cashAfterLabel.setText("Cash left: " + Formatters.money(confirmation.cashAfterCents()));
    cards.show(body, SUCCESS_CARD);
  }

  /**
   * Reads the shares field as a whole number.
   *
   * @param text what was typed
   * @return the number, or 0 if it isn't a whole number
   */
  private static long parseShares(String text) {
    try {
      return Long.parseLong(text.strip());
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private static String newOrderId() {
    return UUID.randomUUID().toString();
  }

  /**
   * Runs an action on the Swing thread: now if this is the Swing thread, otherwise soon. The
   * presenter updates the view model from the background buy, so redraws must be moved here.
   *
   * @param action what to run
   */
  private static void onSwingThread(Runnable action) {
    if (SwingUtilities.isEventDispatchThread()) {
      action.run();
    } else {
      SwingUtilities.invokeLater(action);
    }
  }
}
