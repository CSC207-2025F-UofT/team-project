package view;

import interfaceadapters.ViewModel;
import interfaceadapters.editevents.CalenderState;
import interfaceadapters.editevents.Controller;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The event editor form (use case 4): shows one block's details and lets the student change its
 * title, description, day, start time and length.
 *
 * <p>It redraws whenever the view model's state changes.
 */
public class EventEditorView extends JPanel implements PropertyChangeListener {

  private final ViewModel<CalenderState> viewModel;
  private final Controller controller;

  // the form - input boxes that show and edit the event
  private final JTextField idField = new JTextField(20);
  private final JTextField titleField = new JTextField(20);
  private final JTextField descriptionField = new JTextField(20);
  private final JComboBox<String> weekdayBox =
      new JComboBox<>(weekdayNames()); // drop-down selection box
  private final JTextField timeField = new JTextField(6); // typed as HH:mm
  private final JTextField durationField = new JTextField(6);

  // buttons and labels
  private final JButton viewButton = new JButton("View event");
  private final JButton saveButton = new JButton("Save changes");
  private final JLabel errorLabel = new JLabel(" "); // " " keeps its height when its empty

  /**
   * Builds the form and shows the current state.
   *
   * @param viewModel where the form's state comes from
   * @param controller where button clicks are sent
   */
  public EventEditorView(ViewModel<CalenderState> viewModel, Controller controller) {
    this.viewModel = viewModel;
    this.controller = controller;

    viewModel.addPropertyChangeListener(
        this); // receives signal from ViewModel via firePropertyChange during setState function

    idField.setEditable(false); // the id is filled in when an event is opened, never typed

    buildLayout();
    connectActions();
    showState(viewModel.getState());
  }

  // Layout
  private void buildLayout() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // grid of label + input pairs, two columns
    JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
    form.add(new JLabel("Event ID"));
    form.add(idField);
    form.add(new JLabel("Title"));
    form.add(titleField);
    form.add(new JLabel("Description"));
    form.add(descriptionField);
    form.add(new JLabel("Day"));
    form.add(weekdayBox);
    form.add(new JLabel("Start time (HH:mm)"));
    form.add(timeField);
    form.add(new JLabel("Duration (minutes)"));
    form.add(durationField);

    // keeps the form at its natural size instead of stretching with the window
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
    top.add(form);
    add(top, BorderLayout.CENTER);

    // button row and error row stacked at the bottom
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    buttons.add(viewButton);
    buttons.add(saveButton);

    errorLabel.setForeground(new Color(180, 0, 0)); // color red
    JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT));
    info.add(errorLabel);

    JPanel bottom = new JPanel();
    bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
    bottom.add(buttons);
    bottom.add(info);
    add(bottom, BorderLayout.SOUTH);
  }

  // User action -> Controller
  private void connectActions() {
    viewButton.addActionListener(
        e -> onView()); // addActionListener runs every time the button is clicked
    saveButton.addActionListener(e -> onSave());
  }

  private void onView() {
    String id = idField.getText().strip();
    if (id.isEmpty()) {
      errorLabel.setText("Enter an event ID first");
      return;
    }
    controller.viewEvent(id);
  }

  private void onSave() {
    String id = idField.getText().strip();
    if (id.isEmpty()) {
      errorLabel.setText("Enter an event ID first");
      return;
    }
    LocalTime time = readTime();
    if (time == null) {
      return; // readTime already showed the error
    }
    Integer duration = readDuration();
    if (duration == null) {
      return; // readDuration already showed the error
    }
    DayOfWeek weekday =
        DayOfWeek.valueOf(((String) weekdayBox.getSelectedItem()).toUpperCase(Locale.ENGLISH));
    controller.editEvent(
        id, titleField.getText(), descriptionField.getText(), time, weekday, duration);
  }

  // ViewModel -> screen
  // Called everytime presenter calls viewModel.setState()
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    showState(viewModel.getState());
  }

  /**
   * Fills the form from the state, or shows the error message if the last action failed.
   *
   * @param state the state to show
   */
  public void showState(CalenderState state) {
    if (state.getError()
        != null) { // ran if presenter sends an error (prepareFailview) with the message
      errorLabel.setText(state.getError());
      return;
    }
    // Successful action or starting screen: fill the form from the state
    if (state.getEventId() != null) {
      idField.setText(state.getEventId());
    }
    titleField.setText(state.getTitle());
    descriptionField.setText(state.getDescription());
    if (!state.getWeekdayLabel().isEmpty()) {
      weekdayBox.setSelectedItem(state.getWeekdayLabel());
    }
    timeField.setText(state.getTimeLabel());
    durationField.setText(
        state.getEventId() == null ? "" : String.valueOf(state.getDurationMinutes()));
    errorLabel.setText(" ");
  }

  // Helpers
  private LocalTime readTime() {
    try {
      return LocalTime.parse(timeField.getText().strip()); // expects HH:mm, e.g. 09:30
    } catch (DateTimeParseException e) {
      errorLabel.setText("Start time must look like 09:30");
      return null;
    }
  }

  private Integer readDuration() {
    String text = durationField.getText().strip();
    if (text.isEmpty()) {
      errorLabel.setText("Enter the duration in minutes");
      return null;
    }
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) { // non-whole number error
      errorLabel.setText("Duration must be a whole number");
      return null;
    }
  }

  private static String[] weekdayNames() {
    DayOfWeek[] days = DayOfWeek.values();
    String[] names = new String[days.length];
    for (int i = 0; i < days.length; i++) {
      names[i] =
          days[i].getDisplayName(
              TextStyle.FULL, Locale.ENGLISH); // "Monday" matches the presenter's label
    }
    return names;
  }
}
