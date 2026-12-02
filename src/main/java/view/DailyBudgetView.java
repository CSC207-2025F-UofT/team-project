package view;

import interface_adapter.daily_budget.DailyBudgetController;
import interface_adapter.daily_budget.DailyBudgetState;
import interface_adapter.daily_budget.DailyBudgetState.BudgetSummary;
import interface_adapter.daily_budget.DailyBudgetViewModel;
import interface_adapter.daily_budget.DailyBudgetViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import use_case.daily_budget.DailyBudgetTripOption;

/** Lets a signed-in member view a day and change the trip's daily budget. */
public final class DailyBudgetView extends JPanel implements DailyBudgetViewModelListener {
  private static final Color ERROR_COLOR = new Color(165, 27, 41);

  private final DailyBudgetViewModel model;
  private DailyBudgetController controller;
  private Runnable backAction = () -> {};
  private List<DailyBudgetTripOption> displayedTrips = List.of();
  private BudgetSummary displayedSummary;
  private boolean updatingPickers;

  private final JComboBox<DailyBudgetTripOption> trips = new JComboBox<>();
  private final JComboBox<LocalDate> days = new JComboBox<>();
  private final JTextField budget = new JTextField(10);
  private final JButton update = new JButton("Update Budget");
  private final JLabel feedback = new JLabel(" ");
  private final JPanel summary = new JPanel();

  /**
   * Builds the budget screen and subscribes it to the view model.
   *
   * @param model the model that publishes trip choices, summaries, and feedback
   */
  public DailyBudgetView(DailyBudgetViewModel model) {
    super(new BorderLayout(0, 8));
    this.model = model;
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

    final JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
    final JButton back = new JButton("Back");
    back.addActionListener(event -> backAction.run());
    final JLabel title = emphasized("Daily Budget");
    Theme.heading(title, 24f);
    controls.add(row(back, title));
    controls.add(row(labelFor("Trip", trips), trips));
    controls.add(row(labelFor("Day", days), days));
    controls.add(row(labelFor("Daily budget", budget), budget, update));
    controls.add(row(feedback));
    add(controls, BorderLayout.NORTH);

    summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
    summary.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    final JScrollPane scroll = new JScrollPane(summary);
    scroll.setPreferredSize(new Dimension(470, 270));
    add(scroll, BorderLayout.CENTER);

    trips.addActionListener(event -> {
      if (!updatingPickers) {
        selectTrip();
      }
    });
    days.addActionListener(event -> {
      if (!updatingPickers) {
        requestDay();
      }
    });
    update.addActionListener(event -> {
      final DailyBudgetTripOption trip = selectedTrip();
      if (trip != null) {
        controller.changeBudget(trip.getId(), selectedDay(), budget.getText());
      }
    });

    selectTrip();
    model.addListener(this);
  }

  /**
   * Connects the trip and day controls to the budget use case.
   *
   * @param controller the controller that handles budget requests
   */
  public void setDailyBudgetController(DailyBudgetController controller) {
    this.controller = controller;
  }

  /**
   * Sets where the Back button takes the user.
   *
   * @param backAction the action to run when the user clicks Back
   */
  public void setBackAction(Runnable backAction) {
    this.backAction = backAction;
  }

  /** Refreshes changed controls or results and shows any feedback. */
  @Override
  public void stateChanged() {
    final DailyBudgetState state = model.getState();
    if (!displayedTrips.equals(state.getTrips())) {
      displayedTrips = state.getTrips();
      updatingPickers = true;
      trips.setModel(new DefaultComboBoxModel<>(displayedTrips.toArray(new DailyBudgetTripOption[0])));
      updatingPickers = false;
      selectTrip();
      return;
    }
    if (state.getSummary() != null && state.getSummary() != displayedSummary) {
      displayedSummary = state.getSummary();
      renderSummary(displayedSummary);
    }
    showFeedback(state.getMessage().isEmpty() ? " " : state.getMessage(), state.hasError());
  }

  /** Loads the selected trip's date range and requests its first day. */
  private void selectTrip() {
    final DailyBudgetTripOption trip = selectedTrip();
    final boolean hasTrip = trip != null;
    days.setEnabled(hasTrip);
    budget.setEnabled(hasTrip);
    update.setEnabled(hasTrip);
    displayedSummary = null;
    summary.removeAll();
    budget.setText("");
    showFeedback(" ", false);

    final DefaultComboBoxModel<LocalDate> dayOptions = new DefaultComboBoxModel<>();
    if (hasTrip) {
      trip.getStart().datesUntil(trip.getEnd()).forEach(dayOptions::addElement);
      dayOptions.addElement(trip.getEnd());
    }
    updatingPickers = true;
    days.setModel(dayOptions);
    updatingPickers = false;
    if (hasTrip) {
      requestDay();
    } else {
      summary.add(new JLabel("You don't have any trips yet."));
      refreshSummary();
    }
  }

  /** Returns the selected trip, or {@code null} if there is none. */
  private DailyBudgetTripOption selectedTrip() {
    return (DailyBudgetTripOption) trips.getSelectedItem();
  }

  /** Returns the selected day, or {@code null} if there is none. */
  private LocalDate selectedDay() {
    return (LocalDate) days.getSelectedItem();
  }

  /** Requests a summary for the current selection. */
  private void requestDay() {
    final DailyBudgetTripOption trip = selectedTrip();
    if (trip != null) {
      controller.showDay(trip.getId(), selectedDay());
    }
  }

  /** Displays the selected day's spending and the full trip projection. */
  private void renderSummary(BudgetSummary data) {
    budget.setText(data.getDailyBudget());
    summary.removeAll();
    summary.add(emphasized("Budget for " + data.getDate()));
    addSectionSpace();
    summary.add(new JLabel("Allowed: " + data.getAllowance()));
    summary.add(new JLabel("Daily budget: " + data.getDailyBudget()
        + "   Carry-over: " + data.getCarryOver()));
    summary.add(progressBar(data.getDailyProgress(), data.isDayOverBudget()));
    addSectionSpace();
    summary.add(new JLabel("Spent: " + data.getSpent()));
    if (data.isDayOverBudget()) addWarning("Over the day's allowance by " + data.getDayOverage());
    else summary.add(new JLabel("Left: " + data.getRemaining()));
    addSectionSpace();
    summary.add(emphasized("Spending by category"));
    if (data.getCategoryLines().isEmpty()) summary.add(new JLabel("No expenses for this day."));
    for (String line : data.getCategoryLines()) {
      final JLabel category = new JLabel(line);
      category.setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 0));
      summary.add(category);
    }
    addSectionSpace();
    summary.add(emphasized("Projected trip cost: " + data.getProjectedCost()
        + " of " + data.getTotalBudget()));
    summary.add(progressBar(data.getTripProgress(), data.isTripOverBudget()));
    if (data.isTripOverBudget()) addWarning("Projected to go over the trip budget by " + data.getProjectedOverage());
    else summary.add(new JLabel("Within the trip budget at this pace."));
    refreshSummary();
  }

  private void addSectionSpace() {
    summary.add(javax.swing.Box.createVerticalStrut(12));
  }

  private static javax.swing.JProgressBar progressBar(int value, boolean overBudget) {
    final javax.swing.JProgressBar bar = new javax.swing.JProgressBar(0, 100);
    bar.setValue(value);
    bar.setStringPainted(true);
    bar.setString(value + "%");
    bar.setForeground(overBudget ? ERROR_COLOR : new Color(44, 142, 105));
    bar.setAlignmentX(Component.LEFT_ALIGNMENT);
    return bar;
  }

  /** Displays feedback using the error color when the request failed. */
  private void showFeedback(String message, boolean error) {
    feedback.setForeground(error ? ERROR_COLOR : getForeground());
    feedback.setText(message);
  }

  /** Adds a highlighted warning to the budget summary. */
  private void addWarning(String message) {
    final JLabel label = emphasized(message);
    label.setForeground(ERROR_COLOR);
    summary.add(label);
  }

  /** Lays out and repaints the updated summary. */
  private void refreshSummary() {
    summary.revalidate();
    summary.repaint();
  }

  /** Creates a bold label for a heading or warning. */
  private static JLabel emphasized(String text) {
    final JLabel label = new JLabel(text);
    label.setFont(label.getFont().deriveFont(Font.BOLD));
    return label;
  }

  /** Associates a label with its control for accessibility. */
  private static JLabel labelFor(String text, Component component) {
    final JLabel label = new JLabel(text);
    label.setLabelFor(component);
    return label;
  }

  /** Groups related controls on one line. */
  private static JPanel row(Component... components) {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING));
    for (Component component : components) {
      panel.add(component);
    }
    return panel;
  }

}
