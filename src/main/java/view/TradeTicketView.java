package view;

import interfaceadapter.ViewNames;
import interfaceadapter.buy.BuyConfirmation;
import interfaceadapter.buy.BuyController;
import interfaceadapter.buy.BuyPreview;
import interfaceadapter.buy.BuyState;
import interfaceadapter.buy.BuyViewModel;
import interfaceadapter.buy.PreviewBuyController;
import interfaceadapter.navigation.NavigationController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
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


  /** Shown when the buy stops unexpectedly, for example because the database failed. */
  static final String UNEXPECTED_ERROR = "Your order could not be saved. Please try again";

  private static final String FORM_CARD = "form";
  private static final String SUCCESS_CARD = "success";

  final JTextField tickerField = Theme.textField();
  final JTextField sharesField = Theme.textField();
  final JButton buyButton = Theme.primaryButton("Buy");
  final JLabel errorLabel = Theme.label(" ", 13, false, Theme.DOWN);

  /** Shown in the estimate rows until the order on the form has been priced. */
  static final String NO_ESTIMATE = "—";

  final JLabel estimatedPriceValue = Theme.body(NO_ESTIMATE);
  final JLabel estimatedCommissionValue = Theme.body(NO_ESTIMATE);
  final JLabel estimatedTotalValue = Theme.bodyBold(NO_ESTIMATE);

  final JLabel boughtLabel = Theme.body(" ");
  final JLabel priceValue = Theme.body(" ");
  final JLabel commissionValue = Theme.body(" ");
  final JLabel totalCostValue = Theme.bodyBold(" ");
  final JLabel cashAfterValue = Theme.body(" ");
  final JButton doneButton = Theme.primaryButton("Done");

  /** The latest background buy, so tests can wait for it. */
  SwingWorker<Void, Void> lastAttempt;

  /** The latest background preview, so tests can wait for it. */
  SwingWorker<Void, Void> lastPreview;

  /** How long typing must pause before the order is priced, in milliseconds. */
  private static final int PREVIEW_DELAY_MS = 300;

  /** Prices the order once typing pauses, so each key press doesn't fetch a price. */
  private final Timer previewTimer = new Timer(PREVIEW_DELAY_MS, e -> requestPreview());

  /** Where the order is sent to be priced; set by the app after the use case is built. */
  private PreviewBuyController previewController;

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
    add(body, BorderLayout.CENTER);

    // A changed order is a new order, so it gets a new id (decision 8), and a new estimate.
    previewTimer.setRepeats(false);
    DocumentListener orderChanged = new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        orderChanged();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        orderChanged();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        orderChanged();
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
   * Sets where the order is sent to be priced, so the fee and estimated total show before
   * "Buy" is clicked. The app calls this once, after building the preview use case.
   *
   * @param previewController the controller to call
   */
  public void setPreviewController(PreviewBuyController previewController) {
    this.previewController = previewController;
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

  /** The width of everything inside a card, in pixels. */
  private static final int CARD_CONTENT_WIDTH = 360;

  /** The width of the text fields, in pixels. */
  private static final int FIELD_WIDTH = 180;

  private JComponent form() {
    CardBuilder card = new CardBuilder();
    card.add(Theme.h1("Buy shares"), 0);
    card.add(Theme.small("Market order: fills at the current price"), 6);
    card.add(row(Theme.body("Stock"), sized(tickerField, SwingConstants.LEFT)), 32);
    card.add(row(Theme.body("Shares"), sized(sharesField, SwingConstants.RIGHT)), 16);
    card.add(divider(), 28);
    card.add(row(Theme.body("Price per share (est.)"), estimatedPriceValue), 20);
    card.add(row(Theme.body("Commission"), estimatedCommissionValue), 12);
    card.add(row(Theme.bodyBold("Estimated total"), estimatedTotalValue), 12);
    card.add(divider(), 20);
    card.add(centred(errorLabel), 20);
    card.add(fullWidth(buyButton), 12);
    card.add(centred(Theme.footnote("Buy is disabled while an order is sent")), 16);
    return centredOnPage(card.panel);
  }

  private JComponent successScreen() {
    CardBuilder card = new CardBuilder();
    card.add(Theme.label("Order filled", 28, true, Theme.UP), 0);
    card.add(boughtLabel, 6);
    card.add(divider(), 28);
    card.add(row(Theme.body("Price per share"), priceValue), 20);
    card.add(row(Theme.body("Commission"), commissionValue), 12);
    card.add(row(Theme.bodyBold("Total cost"), totalCostValue), 12);
    card.add(divider(), 20);
    card.add(row(Theme.body("Cash left"), cashAfterValue), 20);
    card.add(fullWidth(doneButton), 32);
    return centredOnPage(card.panel);
  }

  /** Stacks components in a rounded card, one per row, each as wide as the card. */
  private static final class CardBuilder {
    private final RoundedPanel panel = new RoundedPanel(new GridBagLayout(), Theme.SURFACE, 20);
    private int row;

    CardBuilder() {
      panel.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
      // An invisible strut fixes the card's width.
      add(Box.createHorizontalStrut(CARD_CONTENT_WIDTH), 0);
    }

    void add(Component component, int spaceAbove) {
      GridBagConstraints c = new GridBagConstraints();
      c.gridx = 0;
      c.gridy = row++;
      c.weightx = 1;
      c.fill = GridBagConstraints.HORIZONTAL;
      c.insets = new Insets(spaceAbove, 0, 0, 0);
      panel.add(component, c);
    }
  }

  /** A label on the left and a value or field on the right. */
  private static JComponent row(JComponent left, JComponent right) {
    JPanel row = new JPanel(new BorderLayout(16, 0));
    row.setOpaque(false);
    row.add(left, BorderLayout.WEST);
    if (right instanceof JLabel value) {
      // A value fills the rest of the row and sits on the right, so it's never clipped.
      value.setHorizontalAlignment(SwingConstants.RIGHT);
      // Room for the last digit, which some fonts draw a pixel past the measured width.
      value.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));
      row.add(value, BorderLayout.CENTER);
    } else {
      row.add(right, BorderLayout.EAST);
    }
    return row;
  }

  private static JComponent sized(JTextField field, int alignment) {
    field.setPreferredSize(new Dimension(FIELD_WIDTH, 40));
    field.setHorizontalAlignment(alignment);
    return field;
  }

  private static JComponent fullWidth(JButton button) {
    JPanel holder = new JPanel(new BorderLayout());
    holder.setOpaque(false);
    holder.add(button, BorderLayout.CENTER);
    return holder;
  }

  private static JComponent centred(JLabel label) {
    label.setHorizontalAlignment(SwingConstants.CENTER);
    return label;
  }

  private static JComponent divider() {
    JPanel line = new JPanel();
    line.setBackground(Theme.BORDER);
    line.setPreferredSize(new Dimension(1, 1));
    return line;
  }

  /** Puts a card in the middle of the page, near the top. */
  private static JComponent centredOnPage(JComponent card) {
    JPanel page = new JPanel(new GridBagLayout());
    page.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.anchor = GridBagConstraints.NORTH;
    c.weightx = 1;
    c.weighty = 1;
    c.insets = new Insets(24, 0, 0, 0);
    page.add(card, c);
    return page;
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
        try {
          get();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
          // Trying again is safe: it sends the same order id, so it can't buy twice.
          errorLabel.setText("! " + UNEXPECTED_ERROR);
        }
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
      showPreview(state.preview());
      cards.show(body, FORM_CARD);
      return;
    }
    boughtLabel.setText("Bought " + confirmation.shares() + " " + confirmation.ticker()
        + " at the market price.");
    priceValue.setText(Formatters.money(confirmation.pricePerShareCents()));
    commissionValue.setText(Formatters.money(confirmation.commissionCents()));
    totalCostValue.setText(Formatters.money(confirmation.totalCostCents()));
    cashAfterValue.setText(Formatters.money(confirmation.cashAfterCents()));
    // The values' widths changed, so the rows must be laid out again.
    body.revalidate();
    body.repaint();
    cards.show(body, SUCCESS_CARD);
  }

  /** Starts a new order: a new id, the old estimate hidden, and a new one asked for soon. */
  private void orderChanged() {
    orderId = newOrderId();
    showPreview(buyViewModel.getState().preview());
    previewTimer.restart();
  }

  /**
   * Prices the order on the form in the background. Package-private so tests can run it
   * without waiting for the timer.
   */
  void requestPreview() {
    previewTimer.stop();
    if (previewController == null) {
      return;
    }
    String ticker = tickerField.getText();
    long shares = parseShares(sharesField.getText());
    PreviewBuyController controller = previewController;
    lastPreview = new SwingWorker<>() {
      @Override
      protected Void doInBackground() {
        controller.execute(ticker, shares);
        return null;
      }
    };
    lastPreview.execute();
  }

  /**
   * Shows the estimate, but only if it prices the order now on the form; an estimate for an
   * order the user has since changed shows as {@link #NO_ESTIMATE}.
   *
   * @param preview the latest estimate, or {@code null} if there is none
   */
  private void showPreview(BuyPreview preview) {
    boolean current = preview != null
        && preview.ticker().equalsIgnoreCase(tickerField.getText().strip())
        && preview.shares() == parseShares(sharesField.getText());
    if (!current) {
      estimatedPriceValue.setText(NO_ESTIMATE);
      estimatedCommissionValue.setText(NO_ESTIMATE);
      estimatedTotalValue.setText(NO_ESTIMATE);
      return;
    }
    estimatedPriceValue.setText(Formatters.money(preview.pricePerShareCents()));
    estimatedCommissionValue.setText(Formatters.money(preview.commissionCents()));
    estimatedTotalValue.setText(Formatters.money(preview.estimatedTotalCents()));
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
