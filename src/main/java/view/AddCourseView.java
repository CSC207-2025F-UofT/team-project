package view;

import interface_adapter.add_course.AddCourseController;
import interface_adapter.add_course.AddCourseState;
import interface_adapter.add_course.AddCourseViewModel;
import interface_adapter.add_course.AddCourseViewModelListener;
import interface_adapter.undo.UndoController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Arrays;
import java.util.List;

/** The View for adding courses to the logged-in student. */
public class AddCourseView extends JPanel implements AddCourseViewModelListener {

  private static final Color TEXT_COLOR = new Color(35, 40, 45);
  private static final Color MUTED_COLOR = new Color(95, 105, 115);
  private static final Color ERROR_COLOR = new Color(180, 35, 35);

  private final AddCourseViewModel addCourseViewModel;
  private final JTextField coursesInputField = new JTextField(20);
  private final JLabel messageLabel = new JLabel(" ");
  private final JLabel coursesLabel = new JLabel(" ");
  private UndoController undoController;
  private AddCourseController addCourseController;

  public AddCourseView(AddCourseViewModel addCourseViewModel) {
    this.addCourseViewModel = addCourseViewModel;
    this.addCourseViewModel.addListener(this);

    final JLabel title = new JLabel(AddCourseViewModel.TITLE_LABEL);
    title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
    title.setForeground(TEXT_COLOR);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    coursesLabel.setForeground(MUTED_COLOR);
    coursesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    final LabelTextPanel coursesInfo =
            new LabelTextPanel(new JLabel(AddCourseViewModel.COURSES_LABEL), coursesInputField);
    coursesInfo.setBackground(Color.WHITE);

    final JButton addButton = new JButton(AddCourseViewModel.ADD_BUTTON_LABEL);
    addButton.addActionListener(evt -> {
      if (addCourseController != null) {
        final List<String> rawCodes = Arrays.asList(coursesInputField.getText().split(","));
        addCourseController.execute(rawCodes);
      }
    });

    final JButton backButton = new JButton("Back");
    backButton.addActionListener(evt -> {
      if (addCourseController != null) {
        addCourseController.switchToLoggedInView();
      }
    });

    final JButton undoButton = new JButton("Undo");
    undoButton.addActionListener(evt -> {
      if (undoController != null) {
        undoController.execute();
      }
    });

    final JPanel buttons = new JPanel();
    buttons.setBackground(Color.WHITE);
    buttons.add(addButton);
    buttons.add(backButton);
    buttons.add(undoButton);

    final JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
    column.setBackground(Color.WHITE);
    column.add(title);
    column.add(Box.createVerticalStrut(14));
    column.add(coursesInfo);
    column.add(buttons);
    column.add(messageLabel);
    column.add(Box.createVerticalStrut(6));
    column.add(coursesLabel);

    setLayout(new GridBagLayout());
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    add(column);
  }

  @Override
  public void stateChanged() {
    final AddCourseState state = addCourseViewModel.getState();
    if (state.getError() != null) {
      messageLabel.setText(state.getError());
      messageLabel.setForeground(ERROR_COLOR);
    } else {
      messageLabel.setText(state.getMessage() == null ? " " : state.getMessage());
      messageLabel.setForeground(TEXT_COLOR);
      coursesInputField.setText("");
    }
    coursesLabel.setText("Your courses: " + String.join(", ", state.getCourses()));
  }

  public void setAddCourseController(AddCourseController addCourseController) {
    this.addCourseController = addCourseController;
  }
  public void setUndoController(UndoController undoController) {
    this.undoController = undoController;
  }
}
