package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.add_course.AddCourseController;
import interface_adapter.job_grouping.CreateJobGroupController;
import interface_adapter.job_grouping.CreateJobGroupViewModel;
import interface_adapter.job_list.JobListController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import interface_adapter.skills_list.SkillListController;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** The View for when the user is logged into the program. */
public class LoggedInView extends JPanel implements ActionListener, LoggedInViewModelListener {

  private static final Color TEXT_COLOR = new Color(35, 40, 45);
  private static final Color MUTED_COLOR = new Color(95, 105, 115);

  private final LoggedInViewModel loggedInViewModel;
  private LogoutController logoutController;
  private AddCourseController addCourseController;
  private SkillListController skillListController;
  private JobListController jobListController;
  private ViewManagerModel viewManagerModel;
  private CreateJobGroupViewModel createJobGroupViewModel;
  private CreateJobGroupController createJobGroupController;

  private final JButton filterJobs = new JButton("Filter Jobs");
  private final JButton logOut = new JButton("Log Out");
  private final JLabel username = new JLabel(" ");

  /** Creates the view and binds it to the given view model. */
  public LoggedInView(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
    this.loggedInViewModel.addListener(this);

    final JLabel title = new JLabel("Welcome back");
    title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
    title.setForeground(TEXT_COLOR);

    final JLabel usernameInfo = new JLabel("Signed in as");
    usernameInfo.setForeground(MUTED_COLOR);

    final JButton addCourses = new JButton("Add Courses");
    final JButton viewSkills = new JButton("View Skills");
    final JButton viewJobs = new JButton("View Jobs");
    final JButton jobGroups = new JButton("Job Groups");

    logOut.addActionListener(this);
    addCourses.addActionListener(evt -> {
      if (addCourseController != null) {
        addCourseController.switchToAddCourseView();
        addCourseController.execute(new ArrayList<>());
      }
    });
    viewSkills.addActionListener(evt -> {
      if (skillListController != null) {
        skillListController.execute(loggedInViewModel.getState().getUsername());
      }
    });
    viewJobs.addActionListener(evt -> {
      if (jobListController != null) {
        jobListController.execute(loggedInViewModel.getState().getUsername());
      }
    });
    jobGroups.addActionListener(evt -> {
      if (viewManagerModel != null
          && createJobGroupViewModel != null
          && createJobGroupController != null) {
        final String currentUsername = loggedInViewModel.getState().getUsername();
        createJobGroupViewModel.getState().setUsername(currentUsername);
        createJobGroupController.viewJobGroups(currentUsername);
        viewManagerModel.setState(CreateJobGroupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
      }
    });

    final JPanel column = new JPanel();
    column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
    column.setBackground(Color.WHITE);
    column.add(centered(title));
    column.add(Box.createVerticalStrut(6));
    column.add(centered(usernameInfo));
    column.add(centered(username));
    column.add(Box.createVerticalStrut(20));
//    final JButton[] buttons = {viewJobs, filterJobs, viewSkills, addCourses, jobGroups, logOut};
    final JButton[] buttons = {addCourses, viewSkills, viewJobs, jobGroups ,filterJobs, logOut};
    for (JButton button : buttons) {
      button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
      column.add(centered(button));
      column.add(Box.createVerticalStrut(8));
    }
    column.setPreferredSize(new Dimension(240, column.getPreferredSize().height));

    setLayout(new GridBagLayout());
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    add(column);
  }

  private static Component centered(JLabel label) {
    label.setAlignmentX(Component.CENTER_ALIGNMENT);
    return label;
  }

  private static Component centered(JButton button) {
    button.setAlignmentX(Component.CENTER_ALIGNMENT);
    return button;
  }

  /**
   * React to a button click that results in evt.
   *
   * @param evt the ActionEvent to react to
   */
  public void actionPerformed(ActionEvent evt) {
    if (evt.getSource() == logOut && logoutController != null) {
      logoutController.execute();
    }
  }

  public void setAddCourseController(AddCourseController addCourseController) {
    this.addCourseController = addCourseController;
  }

  public void setSkillListController(SkillListController skillListController) {
    this.skillListController = skillListController;
  }

  public void setJobListController(JobListController jobListController) {
    this.jobListController = jobListController;
  }

  /** Adds a listener to the Filter Jobs button. */
  public void addFilterJobsListener(ActionListener listener) {
    filterJobs.addActionListener(listener);
  }

  public void setLogoutController(LogoutController logoutController) {
    this.logoutController = logoutController;
  }

  public void setViewManagerModel(ViewManagerModel viewManagerModel) {
    this.viewManagerModel = viewManagerModel;
  }

  public void setCreateJobGroupViewModel(CreateJobGroupViewModel createJobGroupViewModel) {
    this.createJobGroupViewModel = createJobGroupViewModel;
  }

  public void setCreateJobGroupController(CreateJobGroupController createJobGroupController) {
    this.createJobGroupController = createJobGroupController;
  }

  /** The logged-in state was updated. */
  @Override
  public void stateChanged() {
    username.setText(loggedInViewModel.getState().getUsername());
  }

  /** A password change attempt occurred. */
  @Override
  public void passwordChanged() {
    LoggedInState state = loggedInViewModel.getState();
    if (state.getPasswordError() == null) {
      JOptionPane.showMessageDialog(this, "password updated for " + state.getUsername());
    } else {
      JOptionPane.showMessageDialog(this, state.getPasswordError());
    }
  }
}
