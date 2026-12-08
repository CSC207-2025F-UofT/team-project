package view;

import interfaceadapters.ViewModel;
import interfaceadapters.scheduler.SchedulerController;
import interfaceadapters.scheduler.SchedulerState;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * The schedule generator screen (use case 3): a form for the planning settings, a Generate button,
 * and lists of the focus blocks made and the tasks that did not fit.
 *
 * <p>It redraws whenever the view model's state changes.
 */
public class SchedulerView extends JPanel implements PropertyChangeListener {

  private final ViewModel<SchedulerState> viewModel;
  private final SchedulerController controller;

  // the form, with sensible defaults so the student can just press Generate
  private final JTextField startDateField = new JTextField(LocalDate.now().toString(), 10);
  private final JTextField daysField = new JTextField("5", 4);
  private final JTextField dayStartField = new JTextField("09:00", 5);
  private final JTextField dayEndField = new JTextField("21:00", 5);
  private final JTextField focusField = new JTextField("50", 4);
  private final JTextField breakField = new JTextField("10", 4);
  private final JButton generateButton = new JButton("Generate schedule");

  // results
  private final DefaultListModel<String> blockListModel = new DefaultListModel<>();
  private final DefaultListModel<String> unscheduledListModel = new DefaultListModel<>();
  private final JLabel statusLabel = new JLabel(" ");
  private final JLabel errorLabel = new JLabel(" "); // " " keeps its height when its empty

  /**
   * Builds the screen and shows the current state.
   *
   * @param viewModel where the screen's state comes from
   * @param controller where button clicks are sent
   */
  public SchedulerView(ViewModel<SchedulerState> viewModel, SchedulerController controller) {
    this.viewModel = viewModel;
    this.controller = controller;

    viewModel.addPropertyChangeListener(
        this); // receives signal from ViewModel via firePropertyChange during setState

    buildLayout();
    connectActions();
    showState(viewModel.getState());
  }

  // Layout
  private void buildLayout() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // form at the top: label / field pairs, then the button
    JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
    form.add(new JLabel("Start date (YYYY-MM-DD)"));
    form.add(startDateField);
    form.add(new JLabel("Number of days"));
    form.add(daysField);
    form.add(new JLabel("Day starts at (HH:mm)"));
    form.add(dayStartField);
    form.add(new JLabel("Day ends at (HH:mm)"));
    form.add(dayEndField);
    form.add(new JLabel("Max focus block (min)"));
    form.add(focusField);
    form.add(new JLabel("Break between blocks (min)"));
    form.add(breakField);

    JPanel top = new JPanel(new BorderLayout(0, 6));
    top.add(form, BorderLayout.CENTER);
    top.add(generateButton, BorderLayout.SOUTH);
    add(top, BorderLayout.NORTH);

    // results in the middle, grow with the window
    JList<String> blockList = new JList<>(blockListModel);
    JList<String> unscheduledList = new JList<>(unscheduledListModel);
    JScrollPane blockScroll = new JScrollPane(blockList);
    blockScroll.setBorder(BorderFactory.createTitledBorder("Generated focus blocks"));
    JScrollPane unscheduledScroll = new JScrollPane(unscheduledList);
    unscheduledScroll.setBorder(BorderFactory.createTitledBorder("Did not fit"));

    JPanel results = new JPanel(new GridLayout(2, 1, 0, 6));
    results.add(blockScroll);
    results.add(unscheduledScroll);
    add(results, BorderLayout.CENTER);

    // status and error at the bottom
    errorLabel.setForeground(Color.RED);
    JPanel bottom = new JPanel(new GridLayout(2, 1));
    bottom.add(statusLabel);
    bottom.add(errorLabel);
    add(bottom, BorderLayout.SOUTH);
  }

  // Button -> controller
  private void connectActions() {
    generateButton.addActionListener(e ->
        controller.generateSchedule(
            startDateField.getText(), daysField.getText(),
            dayStartField.getText(), dayEndField.getText(),
            focusField.getText(), breakField.getText()));
  }

  /**
   * Turns the Generate schedule button on or off, e.g. off while an event is being edited, since
   * generating replaces the focus blocks the editor may be showing.
   *
   * @param enabled true to allow generating
   */
  public void setGenerateEnabled(boolean enabled) {
    generateButton.setEnabled(enabled);
    generateButton.setToolTipText(enabled ? null : "Close the event editor first");
  }

  // called by the ViewModel whenever the state changes
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    showState(viewModel.getState());
  }

  // copies the state onto the screen
  private void showState(SchedulerState state) {
    SchedulerState.FormValues values = state.getFormValues();
    if (values != null) { // only set when the last successful Generate's values are loaded
      setIfPresent(startDateField, values.getStartDate());
      setIfPresent(daysField, values.getNumberOfDays());
      setIfPresent(dayStartField, values.getDayStart());
      setIfPresent(dayEndField, values.getDayEnd());
      setIfPresent(focusField, values.getFocusLength());
      setIfPresent(breakField, values.getBreakLength());
    }
    blockListModel.clear();
    for (String row : state.getBlockRows()) {
      blockListModel.addElement(row);
    }
    unscheduledListModel.clear();
    for (String row : state.getUnscheduledRows()) {
      unscheduledListModel.addElement(row);
    }
    statusLabel.setText(state.getStatus());
    errorLabel.setText(state.getError() == null ? " " : state.getError());
  }

  private static void setIfPresent(JTextField field, String text) {
    if (text != null) {
      field.setText(text);
    }
  }
}
