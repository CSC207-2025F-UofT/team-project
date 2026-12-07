package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.job_grouping.CreateJobGroupController;
import interface_adapter.job_grouping.CreateJobGroupViewModelState;
import interface_adapter.job_grouping.CreateJobGroupViewModel;
import interface_adapter.job_grouping.CreateJobGroupViewModelListener;
import interface_adapter.job_grouping.JobViewModelData;
import interface_adapter.job_grouping.JobGroupViewModelData;
import interface_adapter.logged_in.LoggedInViewModel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** The View for creating job groups and seeing the student's saved groups. */
public class CreateJobGroupView extends JPanel implements CreateJobGroupViewModelListener {

  private final CreateJobGroupViewModel viewModel;

  private final JTextField groupNameInputField = new JTextField(15);
  private final JLabel messageField = new JLabel(" ");
  private final JLabel jobsMessage = new JLabel(" ");

  private final DefaultListModel<JobViewModelData> jobListModel = new DefaultListModel<>();
  private final JList<JobViewModelData> jobList = new JList<>(jobListModel);

  private CreateJobGroupController controller;

  private final JTextArea existingGroups = new JTextArea(10, 30);
  private ViewManagerModel viewManagerModel;

  /**
   * Creates the Create Job Group View.
   *
   * @param viewModel the view model
   */
  public CreateJobGroupView(CreateJobGroupViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    final JLabel title = new JLabel("Job Groups");
    title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));

    final LabelTextPanel groupNameInfo =
            new LabelTextPanel(new JLabel("Group Name"), groupNameInputField);

    jobList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    jobList.setCellRenderer(
            new DefaultListCellRenderer() {
              @Override
              public Component getListCellRendererComponent(
                      JList<?> list, Object value, int index,
                      boolean isSelected, boolean hasFocus) {
                return super.getListCellRendererComponent(
                        list, describe((JobViewModelData) value), index, isSelected, hasFocus);
              }
            });

    final JScrollPane jobScrollPane = new JScrollPane(jobList);
    jobScrollPane.setPreferredSize(new Dimension(520, 200));

    final JButton createGroup = new JButton("Save to Group");
    final JButton back = new JButton("Back");

    createGroup.addActionListener(
            evt -> {
              if (controller != null) {
                final ArrayList<Integer> selectedJobIds = new ArrayList<>();

                for (JobViewModelData job : jobList.getSelectedValuesList()) {
                  selectedJobIds.add(job.getId());
                }

                controller.execute(
                        viewModel.getState().getUsername(),
                        groupNameInputField.getText(),
                        selectedJobIds);
              }
            });

    back.addActionListener(
            evt -> {
              if (viewManagerModel != null) {
                viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
                viewManagerModel.notifyViewChanged();
              }
            });

    existingGroups.setEditable(false);
    final JScrollPane groupsScrollPane = new JScrollPane(existingGroups);

    final JPanel buttons = new JPanel();
    buttons.add(createGroup);
    buttons.add(back);

    final JLabel selectHint =
            new JLabel("Select jobs (Ctrl/Shift-click for several), then enter a group name.");

    this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    this.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

    final JComponent[] components = {
            title,
            selectHint,
            jobScrollPane,
            jobsMessage,
            groupNameInfo,
            messageField,
            buttons,
            new JLabel("Your Job Groups"),
            groupsScrollPane
    };

    for (JComponent component : components) {
      component.setAlignmentX(Component.CENTER_ALIGNMENT);
      this.add(component);
    }
  }

  @Override
  public void stateChanged() {
    final CreateJobGroupViewModelState state = viewModel.getState();

    showAvailableJobs(state.getAvailableJobs(), state.getJobsError());
    showJobGroups(state.getJobGroups());

    if (!state.isSuccess()) {
      messageField.setText(state.getErrorMessage());
    } else if (state.getGroupName() != null) {
      messageField.setText("Saved to group: " + state.getGroupName());
      groupNameInputField.setText("");
      jobList.clearSelection();
    } else {
      messageField.setText(" ");
    }
  }

  private void showAvailableJobs(ArrayList<JobViewModelData> jobs, String error) {
    // Only rebuild the list when the jobs change, so the user's selection is kept otherwise.
    if (!jobs.equals(Collections.list(jobListModel.elements()))) {
      jobListModel.clear();

      for (JobViewModelData job : jobs) {
        jobListModel.addElement(job);
      }
    }

    if (error == null) {
      jobsMessage.setText(" ");
    } else {
      jobsMessage.setText(error);
    }
  }

  private void showJobGroups(ArrayList<JobGroupViewModelData> jobGroups) {
    if (jobGroups.isEmpty()) {
      existingGroups.setText("No job groups yet.");
      return;
    }

    final StringBuilder text = new StringBuilder();

    for (JobGroupViewModelData group : jobGroups) {
      final int size = group.getJobs().size();

      text.append(group.getName())
              .append(" (")
              .append(size)
              .append(size == 1 ? " job)" : " jobs)");

      text.append('\n');

      for (JobViewModelData job : group.getJobs()) {
        text.append("    - ").append(describe(job)).append('\n');
      }

      text.append('\n');
    }

    existingGroups.setText(text.toString());
    existingGroups.setCaretPosition(0);
  }

  private static String describe(JobViewModelData job) {
    final StringBuilder text = new StringBuilder(job.getTitle());

    if (job.getCompany() != null && !job.getCompany().isBlank()) {
      text.append(" - ").append(job.getCompany());
    }

    if (job.getLocations() != null && !job.getLocations().isBlank()) {
      text.append(" (").append(job.getLocations()).append(')');
    }

    return text.toString();
  }

  public void setController(CreateJobGroupController controller) {
    this.controller = controller;
  }

  public void setViewManagerModel(ViewManagerModel viewManagerModel) {
    this.viewManagerModel = viewManagerModel;
  }
}