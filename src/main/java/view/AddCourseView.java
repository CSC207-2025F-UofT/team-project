package view;

import interface_adapter.add_course.AddCourseController;
import interface_adapter.add_course.AddCourseState;
import interface_adapter.add_course.AddCourseViewModel;
import interface_adapter.add_course.AddCourseViewModelListener;
import interface_adapter.undo.UndoController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** The View for adding courses to the logged-in student. */
public class AddCourseView extends JPanel implements AddCourseViewModelListener {

  private static final Color LINKEDIN_BLUE = new Color(10, 102, 194);
  private static final Color TEXT_COLOR = new Color(35, 40, 45);
  private static final Color ERROR_COLOR = new Color(180, 35, 35);

  private final AddCourseViewModel addCourseViewModel;
  private final JTextField coursesInputField = new JTextField(20);
  private final JLabel messageLabel = new JLabel(" ");
  private final DefaultListModel<String> coursesListModel = new DefaultListModel<>();
  private final JList<String> coursesList = new JList<>(coursesListModel);
  private final JLabel coursesLabel = new JLabel(" ");
  private UndoController undoController;
  private AddCourseController addCourseController;

  /** Creates the view and binds it to the given view model. */
  public AddCourseView(AddCourseViewModel addCourseViewModel) {
    this.addCourseViewModel = addCourseViewModel;
    this.addCourseViewModel.addListener(this);

    setLayout(new BorderLayout(0, 12));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

    final JLabel pageTitle = new JLabel(AddCourseViewModel.TITLE_LABEL);
    pageTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
    pageTitle.setForeground(TEXT_COLOR);
    add(pageTitle, BorderLayout.NORTH);

    // Left: course list, right: add-course form
    final JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
    content.setBackground(Color.WHITE);
    content.add(createCoursesPanel());
    content.add(createAddPanel());
    add(content, BorderLayout.CENTER);

    final JButton backButton = new JButton("Back");
    backButton.addActionListener(evt -> {
      if (addCourseController != null) {
        addCourseController.switchToLoggedInView();
      }
    });
    final JPanel footer = new JPanel(new BorderLayout());
    footer.setBackground(Color.WHITE);
    footer.add(backButton, BorderLayout.WEST);
    add(footer, BorderLayout.SOUTH);
  }

  /** Left side: the student's current courses, styled like the skills list. */
  private JPanel createCoursesPanel() {
    final JPanel panel = new JPanel(new BorderLayout(0, 8));
    panel.setBackground(Color.WHITE);

    final JLabel listTitle = new JLabel("Your courses");
    listTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
    listTitle.setForeground(TEXT_COLOR);
    panel.add(listTitle, BorderLayout.NORTH);

    coursesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    coursesList.setBackground(Color.WHITE);
    coursesList.setCellRenderer(new CourseCellRenderer());

    final JScrollPane scrollPane = new JScrollPane(coursesList);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
    panel.add(scrollPane, BorderLayout.CENTER);
    return panel;
  }

  /** Right side: input field, add button, and status message. */
  private JPanel createAddPanel() {
    final JLabel formTitle = new JLabel("Add courses");
    formTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
    formTitle.setForeground(TEXT_COLOR);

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

    final JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.setBackground(Color.WHITE);
    for (JComponent c : new JComponent[] {formTitle, coursesInfo, addButton, messageLabel}) {
      c.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    form.add(formTitle);
    form.add(Box.createVerticalStrut(10));
    form.add(coursesInfo);
    form.add(Box.createVerticalStrut(6));
    form.add(addButton);
    form.add(Box.createVerticalStrut(10));
    form.add(messageLabel);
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

    // Wrapper keeps the form at the top instead of stretching it
    final JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);
    panel.add(form, BorderLayout.NORTH);
    return panel;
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

    coursesListModel.clear();
    for (String course : state.getCourses()) {
      coursesListModel.addElement(course);
    }
  }

  public void setAddCourseController(AddCourseController addCourseController) {
    this.addCourseController = addCourseController;
  }

  /** Same card style as SkillCellRenderer, with the course code as the title. */
  private static class CourseCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(
            JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
      final JPanel card = new JPanel(new BorderLayout());
      card.setOpaque(true);
      card.setBackground(isSelected ? new Color(232, 242, 250) : Color.WHITE);
      card.setBorder(
              BorderFactory.createCompoundBorder(
                      BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 229, 233)),
                      BorderFactory.createEmptyBorder(12, 14, 12, 14)));

      final JLabel title = new JLabel(String.valueOf(value));
      title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
      title.setForeground(LINKEDIN_BLUE);
      card.add(title, BorderLayout.CENTER);
      return card;
    }
  }
  public void setUndoController(UndoController undoController) {
    this.undoController = undoController;
  }
}