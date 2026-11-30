package view;

import interfaceadapter.comparetwostocks.CompareTwoStocksController;
import interfaceadapter.comparetwostocks.CompareTwoStocksState;
import interfaceadapter.comparetwostocks.CompareTwoStocksViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import usecase.comparetwostocks.CompareTwoStocksOutputData;
import usecase.comparetwostocks.StockComparison;
import usecase.shared.roi.RoiEstimate;

/**
 * Lets the user compare the estimated return of the stock being viewed with another stock from
 * their watchlist, side by side.
 */
public class CompareTwoStocksView extends JPanel {
  private static final String[] ROW_NAMES = {
    "Current price", "Shares bought", "Estimated value", "Profit/loss", "Return"
  };

  private static final double DAYS_PER_MONTH = 30.44;
  private static final DateTimeFormatter DATE_FORMAT =
          DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

  private final CompareTwoStocksViewModel viewModel;
  private final CompareTwoStocksController controller;
  private final JComboBox<String> otherBox = new JComboBox<>();
  private final JButton compareButton = new JButton("Compare");
  private final JLabel messageLabel = new JLabel(" ");
  private final DefaultTableModel tableModel = new DefaultTableModel(0, 3) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };
  private final JScrollPane tablePane;

  private String ticker;
  private Double amount;
  private Integer historyYears;

  /**
   * Creates the Compare Two Stocks view and connects it to its view model and controller.
   *
   * @param viewModel The view model holding the comparison to show
   * @param controller The controller used to request comparisons
   */
  public CompareTwoStocksView(CompareTwoStocksViewModel viewModel,
                              CompareTwoStocksController controller) {
    this.viewModel = viewModel;
    this.controller = controller;
    setLayout(new BorderLayout(0, 4));
    setBorder(BorderFactory.createTitledBorder("Compare with another stock"));

    final JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
    inputs.add(new JLabel("Compare with"));
    inputs.add(otherBox);
    inputs.add(compareButton);
    inputs.add(messageLabel);
    add(inputs, BorderLayout.NORTH);

    final JTable table = new JTable(tableModel);
    table.setFillsViewportHeight(true);
    table.setPreferredScrollableViewportSize(
            new Dimension(500, table.getRowHeight() * ROW_NAMES.length));
    tablePane = new JScrollPane(table);
    tablePane.setVisible(false);
    add(tablePane, BorderLayout.CENTER);

    compareButton.addActionListener(event -> requestComparison());
    otherBox.addActionListener(event -> updateControls());
    viewModel.addPropertyChangeListener(event -> SwingUtilities.invokeLater(() -> {
      if (CompareTwoStocksViewModel.OPTIONS_PROPERTY.equals(event.getPropertyName())) {
        displayOptions(viewModel.getState());
      } else {
        displayResult(viewModel.getState());
      }
    }));
    updateControls();
  }

  /**
   * Sets the stock and the estimate parameters to compare with. Called whenever the user views a
   * different stock or makes a new estimate.
   *
   * @param ticker The ticker of the stock being viewed, or null if none is selected
   * @param amount The amount of the current estimate, or null if there is no estimate yet
   * @param historyYears The history length of the current estimate, or null if there is none
   */
  public void setParameters(String ticker, Double amount, Integer historyYears) {
    final boolean tickerChanged = !Objects.equals(this.ticker, ticker);
    final boolean changed = tickerChanged || !Objects.equals(this.amount, amount)
            || !Objects.equals(this.historyYears, historyYears);
    this.ticker = ticker;
    this.amount = amount;
    this.historyYears = historyYears;

    if (changed) {
      // An old comparison no longer matches the new stock or estimate, and late results for it
      // must be ignored.
      viewModel.setParameters(ticker, amount, historyYears);
    }
    if (tickerChanged && ticker != null) {
      controller.loadOptions(ticker);
    }
    updateControls();
  }

  private void requestComparison() {
    final String currentTicker = ticker;
    final String otherTicker = (String) otherBox.getSelectedItem();
    final double investAmount = amount;
    final int years = historyYears;
    compareButton.setEnabled(false);
    messageLabel.setText("Comparing…");

    // Run the API calls off the Swing thread.
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.execute(currentTicker, otherTicker, investAmount, years);
        return null;
      }

      @Override
      protected void done() {
        updateControls();
      }
    }.execute();
  }

  private void displayOptions(CompareTwoStocksState state) {
    otherBox.removeAllItems();
    for (String option : state.getOptions()) {
      otherBox.addItem(option);
    }
    updateControls();
  }

  private void displayResult(CompareTwoStocksState state) {
    final CompareTwoStocksOutputData result = state.getResult();
    if (result == null) {
      tablePane.setVisible(false);
      messageLabel.setText(state.getErrorMessage() == null ? " "
              : "<html><font color='red'>" + state.getErrorMessage() + "</font></html>");
      revalidate();
      return;
    }

    final StockComparison current = result.getCurrent();
    final StockComparison other = result.getOther();
    tableModel.setColumnIdentifiers(new String[] {"", current.getTicker(), other.getTicker()});
    tableModel.setRowCount(0);
    for (int row = 0; row < ROW_NAMES.length; row++) {
      tableModel.addRow(new Object[] {ROW_NAMES[row], format(current.getEstimate(), row),
          format(other.getEstimate(), row)});
    }
    tablePane.setVisible(true);

    if (result.isHistoryShortened()) {
      // Extension 2b: tell the user a shorter period was used, and why.
      messageLabel.setText(String.format("<html>Based on the %s both stocks have (since %s).<br>"
              + "One stock has less than %d year(s) of history.</html>",
              describePeriod(result.getStartDate(), result.getEndDate()),
              DATE_FORMAT.format(result.getStartDate()), result.getRequestedHistoryLength()));
    } else {
      messageLabel.setText("Based on " + result.getRequestedHistoryLength()
              + " year(s) of history");
    }
    revalidate();
  }

  /** Describes a period in whole months, for example "6 months". */
  private static String describePeriod(LocalDate startDate, LocalDate endDate) {
    final long months = Math.max(1, Math.round(ChronoUnit.DAYS.between(startDate, endDate)
            / DAYS_PER_MONTH));
    return months == 1 ? "1 month" : months + " months";
  }

  private static String format(RoiEstimate estimate, int row) {
    switch (row) {
      case 0:
        return String.format("$%.2f", estimate.getSharePrice());
      case 1:
        return String.valueOf(estimate.getShares());
      case 2:
        return String.format("$%.2f", estimate.getEstimatedValue());
      case 3:
        return String.format("$%.2f", estimate.getProfit());
      default:
        return String.format("%.2f%%", estimate.getPercentageReturn());
    }
  }

  private void updateControls() {
    final boolean hasOption = otherBox.getSelectedItem() != null;
    compareButton.setEnabled(ticker != null && amount != null && hasOption);
    otherBox.setEnabled(otherBox.getItemCount() > 0);

    if (tablePane.isVisible() || viewModel.getState().getErrorMessage() != null) {
      return;
    }
    if (viewModel.getState().getOptionsErrorMessage() != null) {
      messageLabel.setText(viewModel.getState().getOptionsErrorMessage());
    } else if (ticker != null && otherBox.getItemCount() == 0) {
      messageLabel.setText("Add another stock to your watchlist to compare.");
    } else if (ticker != null && amount == null) {
      messageLabel.setText("Make an estimate above first.");
    } else {
      messageLabel.setText(" ");
    }
  }
}
