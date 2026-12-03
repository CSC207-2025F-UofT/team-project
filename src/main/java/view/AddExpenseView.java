package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseState.ExpenseRow;
import interface_adapter.add_expense.AddExpenseState.TripOption;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.add_expense.AddExpenseViewModelListener;
import interface_adapter.add_expense.LogExpenseController;
import interface_adapter.logged_in.LoggedInViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

/**
 * The View for Use Case 3: Log an expense. A form card at the top logs a new expense, and the
 * trip's expenses are listed below it as rounded cards, in the same style as the Activities screen.
 */
public class AddExpenseView extends JPanel implements AddExpenseViewModelListener {

  private static final float TITLE_SIZE = 22f;
  private static final float HEADING_SIZE = 16f;
  private static final int GAP = 8;
  private static final int CARD_ARC = 18;
  private static final int FORM_ARC = 22;
  private static final int BADGE_SIZE = 28;
  private static final int ROW_HEIGHT = 56;
  private static final int MIN_ROW_WIDTH = 400;
  private static final int LIST_WIDTH = 760;
  private static final int VISIBLE_ROWS = 4;
  private static final int TRIP_PICKER_WIDTH = 240;

  private final AddExpenseViewModel addExpenseViewModel;
  private LogExpenseController logExpenseController;
  private ViewManagerModel viewManagerModel;

  private final JLabel headerLabel = new JLabel("Add Expense");
  private final JComboBox<TripOption> tripBox = new JComboBox<>();
  private boolean updatingTrips = false;
  private final JTextField descriptionField = new JTextField(16);
  private final JTextField amountField = new JTextField(10);
  private final JTextField currencyField = new JTextField(6);
  private final JComboBox<String> categoryBox = new JComboBox<>();
  private final JTextField dateField = new JTextField(10);
  private final JTextField paidByField = new JTextField(10);

  private final JButton saveButton = new JButton("Add expense");
  private final JButton backButton = new JButton("Back");
  private final JLabel statusLabel = new JLabel(" ");
  private final JLabel expenseCount = new JLabel();
  private final JPanel expenseList = new JPanel();

  /**
   * Creates the {@link AddExpenseView} and registers it as a listener on {@code
   * addExpenseViewModel}.
   *
   * @param addExpenseViewModel the view model observed by this panel
   */
  public AddExpenseView(AddExpenseViewModel addExpenseViewModel) {
    this.addExpenseViewModel = addExpenseViewModel;
    this.addExpenseViewModel.addListener(this);

    setLayout(new BorderLayout(0, GAP));
    setBorder(BorderFactory.createEmptyBorder(GAP * 2, GAP * 2, GAP * 2, GAP * 2));

    add(buildHeader(), BorderLayout.NORTH);
    add(buildListSection(), BorderLayout.CENTER);

    Theme.secondary(backButton);
    final JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    backRow.setOpaque(false);
    backRow.add(backButton);
    add(backRow, BorderLayout.SOUTH);

    saveButton.addActionListener(
        evt -> {
          if (logExpenseController != null) {
            final AddExpenseState state = addExpenseViewModel.getState();
            logExpenseController.execute(
                state.getTripId(),
                descriptionField.getText(),
                amountField.getText(),
                currencyField.getText(),
                (String) categoryBox.getSelectedItem(),
                dateField.getText(),
                paidByField.getText());
          }
        });

    tripBox.addActionListener(
        evt -> {
          final TripOption selected = (TripOption) tripBox.getSelectedItem();
          final AddExpenseState state = addExpenseViewModel.getState();
          if (!updatingTrips
              && logExpenseController != null
              && selected != null
              && !selected.getId().equals(state.getTripId())) {
            logExpenseController.selectTrip(state.getUsername(), selected.getId());
          }
        });

    backButton.addActionListener(
        evt -> {
          if (viewManagerModel != null) {
            viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
          }
        });
  }

  /** Builds the title, the trip picker and the form card. */
  private JPanel buildHeader() {
    Theme.heading(headerLabel, TITLE_SIZE);

    final JPanel tripRow = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
    tripRow.setOpaque(false);
    tripBox.setPreferredSize(
        new Dimension(TRIP_PICKER_WIDTH, tripBox.getPreferredSize().height));
    tripRow.add(new JLabel("Trip"));
    tripRow.add(tripBox);

    final JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    for (JComponent part : new JComponent[] {headerLabel, tripRow}) {
      part.setAlignmentX(Component.LEFT_ALIGNMENT);
      header.add(part);
      header.add(Box.createVerticalStrut(GAP));
    }
    final JPanel form = buildFormCard();
    form.setAlignmentX(Component.LEFT_ALIGNMENT);
    header.add(form);
    return header;
  }

  /** Builds the white rounded card holding the expense form. */
  private JPanel buildFormCard() {
    final JLabel sectionTitle = new JLabel("Log an expense");
    Theme.heading(sectionTitle, HEADING_SIZE);

    final JPanel formGrid = new JPanel(new GridLayout(2, 3, GAP * 2, GAP));
    formGrid.setOpaque(false);
    formGrid.add(labeledField("Description", descriptionField));
    formGrid.add(labeledField("Amount", amountField));
    formGrid.add(labeledField("Currency", currencyField));
    formGrid.add(labeledField("Category", categoryBox));
    formGrid.add(labeledField("Date (YYYY-MM-DD)", dateField));
    formGrid.add(labeledField("Paid by", paidByField));

    Theme.accent(saveButton);
    final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    actionRow.setOpaque(false);
    actionRow.add(saveButton);
    actionRow.add(Box.createHorizontalStrut(GAP * 2));
    actionRow.add(statusLabel);

    final JPanel card =
        new RoundedPanel(new BorderLayout(0, GAP * 2), FORM_ARC, Theme.CARD, Theme.MIST, 2);
    card.setBorder(BorderFactory.createEmptyBorder(GAP * 2, GAP * 2, GAP * 2, GAP * 2));
    card.add(sectionTitle, BorderLayout.NORTH);
    card.add(formGrid, BorderLayout.CENTER);
    card.add(actionRow, BorderLayout.SOUTH);
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
    return card;
  }

  /** Builds the "Expenses" heading and the scrolling list of expense cards under it. */
  private JPanel buildListSection() {
    final JLabel expensesTitle = new JLabel("Expenses");
    Theme.heading(expensesTitle, HEADING_SIZE);
    expenseCount.setForeground(Theme.SKY_DARK);
    expenseCount.setFont(expenseCount.getFont().deriveFont(Font.BOLD));

    final JPanel titleRow = new JPanel(new BorderLayout());
    titleRow.setOpaque(false);
    titleRow.setBorder(BorderFactory.createEmptyBorder(GAP, 0, 0, 0));
    titleRow.add(expensesTitle, BorderLayout.WEST);
    titleRow.add(expenseCount, BorderLayout.EAST);

    expenseList.setOpaque(false);
    expenseList.setLayout(new BoxLayout(expenseList, BoxLayout.Y_AXIS));

    final JScrollPane scroll = new JScrollPane(expenseList);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
    scroll.setPreferredSize(new Dimension(LIST_WIDTH, VISIBLE_ROWS * (ROW_HEIGHT + GAP / 2)));

    final JPanel section = new JPanel(new BorderLayout(0, GAP / 2));
    section.setOpaque(false);
    section.add(titleRow, BorderLayout.NORTH);
    section.add(scroll, BorderLayout.CENTER);
    return section;
  }

  /** Builds one expense card: a payer badge, the description and payer, and the amount. */
  private static JPanel buildRow(ExpenseRow expense) {
    final JPanel row =
        new RoundedPanel(new BorderLayout(GAP, 0), CARD_ARC, Theme.CARD, Theme.MIST, 2);
    row.setBorder(BorderFactory.createEmptyBorder(GAP / 2, GAP, GAP / 2, GAP * 2));
    row.setAlignmentX(Component.LEFT_ALIGNMENT);
    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT));
    row.setPreferredSize(new Dimension(MIN_ROW_WIDTH, ROW_HEIGHT));

    final String payer = expense.getPayer() == null ? "" : expense.getPayer();
    final JLabel initial =
        new JLabel(
            payer.isEmpty() ? "?" : payer.substring(0, 1).toUpperCase(), SwingConstants.CENTER);
    initial.setFont(initial.getFont().deriveFont(Font.BOLD));
    initial.setForeground(Theme.INK);
    final JPanel badge =
        new RoundedPanel(new BorderLayout(), BADGE_SIZE, Theme.MINT, Theme.MINT, 1);
    badge.add(initial, BorderLayout.CENTER);
    badge.setPreferredSize(new Dimension(BADGE_SIZE, BADGE_SIZE));
    final JPanel badgeHolder = new JPanel(new GridBagLayout());
    badgeHolder.setOpaque(false);
    badgeHolder.add(badge);

    final JPanel text = new JPanel();
    text.setOpaque(false);
    text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
    final JLabel description = new JLabel(expense.getDescription());
    description.setFont(description.getFont().deriveFont(Font.BOLD));
    text.add(description);
    text.add(new JLabel("Paid by " + payer));

    final JLabel amount = new JLabel(expense.getAmountInHomeCurrency());
    amount.setForeground(Theme.SKY_DARK);
    amount.setFont(amount.getFont().deriveFont(Font.BOLD));

    final JPanel left = new JPanel(new BorderLayout(GAP, 0));
    left.setOpaque(false);
    left.add(badgeHolder, BorderLayout.WEST);
    left.add(text, BorderLayout.CENTER);

    row.add(left, BorderLayout.CENTER);
    row.add(amount, BorderLayout.EAST);
    return row;
  }

  private void refreshTripPicker(AddExpenseState state) {
    updatingTrips = true;
    try {
      tripBox.removeAllItems();
      for (TripOption option : state.getTripOptions()) {
        tripBox.addItem(option);
        if (option.getId().equals(state.getTripId())) {
          tripBox.setSelectedItem(option);
        }
      }
    } finally {
      updatingTrips = false;
    }
  }

  /** Refills the category picker when the offered categories change, keeping the selection. */
  private void refreshCategoryPicker(AddExpenseState state) {
    final List<String> categories = state.getCategoryOptions();
    final List<String> shown = new ArrayList<>();
    for (int i = 0; i < categoryBox.getItemCount(); i++) {
      shown.add(categoryBox.getItemAt(i));
    }
    if (shown.equals(categories)) {
      return;
    }
    final Object selected = categoryBox.getSelectedItem();
    categoryBox.removeAllItems();
    for (String category : categories) {
      categoryBox.addItem(category);
    }
    if (selected != null && categories.contains(selected)) {
      categoryBox.setSelectedItem(selected);
    }
  }

  private static JPanel labeledField(String labelText, Component field) {
    final JPanel panel = new JPanel(new BorderLayout(0, 4));
    panel.setOpaque(false);
    final JLabel label = new JLabel(labelText);
    label.setFont(label.getFont().deriveFont(Font.BOLD));
    panel.add(label, BorderLayout.NORTH);
    panel.add(field, BorderLayout.CENTER);
    return panel;
  }

  /**
   * Sets the controller invoked when the user clicks Add expense.
   *
   * @param logExpenseController the {@link LogExpenseController}
   */
  public void setLogExpenseController(LogExpenseController logExpenseController) {
    this.logExpenseController = logExpenseController;
  }

  /**
   * Sets the {@link ViewManagerModel} used by the Back button to return to {@link LoggedInView}.
   *
   * @param viewManagerModel the shared view manager model
   */
  public void setViewManagerModel(ViewManagerModel viewManagerModel) {
    this.viewManagerModel = viewManagerModel;
  }

  /**
   * Refreshes the header, status message, form fields, and expense list from {@link
   * AddExpenseState}.
   */
  @Override
  public void stateChanged() {
    final AddExpenseState state = addExpenseViewModel.getState();
    final String tripName = state.getTripName();
    headerLabel.setText(
        tripName == null || tripName.isBlank() ? "Add Expense" : "Add Expense - " + tripName);

    refreshTripPicker(state);
    refreshCategoryPicker(state);

    statusLabel.setText(state.getStatusMessage() == null ? " " : state.getStatusMessage());
    statusLabel.setForeground(state.isError() ? Theme.ERROR : Theme.SUCCESS);

    if (state.isClearForm()) {
      descriptionField.setText("");
      amountField.setText("");
      currencyField.setText("");
      dateField.setText("");
      paidByField.setText("");
      if (categoryBox.getItemCount() > 0) {
        categoryBox.setSelectedIndex(0);
      }
    }

    final int count = state.getExpenses().size();
    expenseCount.setText(
        count + (count == 1 ? " expense" : " expenses") + " in " + state.getHomeCurrency());

    expenseList.removeAll();
    if (count == 0) {
      final JLabel empty = new JLabel("No expenses logged yet.");
      empty.setForeground(Theme.SKY_DARK);
      empty.setAlignmentX(Component.LEFT_ALIGNMENT);
      expenseList.add(empty);
    }
    for (ExpenseRow row : state.getExpenses()) {
      expenseList.add(buildRow(row));
      expenseList.add(Box.createVerticalStrut(GAP / 2));
    }
    expenseList.revalidate();
    expenseList.repaint();
  }
}
