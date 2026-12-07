package view;

import interface_adapter.job_filter.JobFilterViewData;
import interface_adapter.job_filter.JobFilterController;
import interface_adapter.job_filter.JobFilterState;
import interface_adapter.job_filter.JobFilterViewModel;
import interface_adapter.job_grouping.CreateJobGroupController;
import interface_adapter.job_grouping.CreateJobGroupViewModelState;
import interface_adapter.job_grouping.CreateJobGroupViewModel;
import interface_adapter.job_grouping.JobGroupViewModelData;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Shows one list of every job for the student, lets them filter it, and lets them add several of
 * the shown jobs to a job group at once.
 */
public class JobFilterView extends JPanel {
  private final DefaultTableModel results =
          new DefaultTableModel(new String[] {"Job", "Company", "Location", "Date", "Salary"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
              return false;
            }
          };
  private final JTable table = new JTable(results);
  private final JLabel status = new JLabel(" ");
  private final JComboBox<String> groupName = new JComboBox<>();
  private final JLabel groupStatus = new JLabel(" ");

  /** The jobs currently shown, in table row order. */
  private List<JobFilterViewData> shownJobs = List.of();

  /**
   * Creates the Job Filter View.
   *
   * @param controller the job filter controller
   * @param model the job filter view model
   * @param groupController the controller used to add the selected jobs to a job group
   * @param groupModel the view model the job group results are published to
   * @param username the logged-in student's username
   * @param onGoBack what to do when the student goes back
   */
  public JobFilterView(
          JobFilterController controller,
          JobFilterViewModel model,
          CreateJobGroupController groupController,
          CreateJobGroupViewModel groupModel,
          String username,
          Runnable onGoBack) {
    super(new BorderLayout(16, 12));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    JPanel criteria = new JPanel();
    criteria.setLayout(new BoxLayout(criteria, BoxLayout.Y_AXIS));
    DateFields start = new DateFields("Application start");
    DateFields end = new DateFields("Application end");
    criteria.add(start);
    criteria.add(end);
    JPanel fields = new JPanel(new GridLayout(0, 2, 6, 6));
    final JTextField company = addField(fields, "Company", 12);
    final JTextField location = addField(fields, "Location", 12);
    final JTextField minimum = addField(fields, "Minimum salary", 8);
    final JTextField maximum = addField(fields, "Maximum salary", 8);
    criteria.add(fields);
    JPanel left = new JPanel(new BorderLayout());
    left.add(criteria, BorderLayout.NORTH);
    add(left, BorderLayout.WEST);

    table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    JPanel right = new JPanel(new BorderLayout());
    right.setBorder(BorderFactory.createTitledBorder("Jobs"));
    right.add(new JScrollPane(table), BorderLayout.CENTER);
    right.add(status, BorderLayout.SOUTH);
    add(right, BorderLayout.CENTER);

    // Pick an existing group or type a new name; the selected jobs are all added to it.
    groupName.setEditable(true);
    JButton addToGroup = new JButton("Add selected to group");
    JPanel grouping = new JPanel(new FlowLayout(FlowLayout.LEFT));
    grouping.add(new JLabel("Select jobs (Ctrl/Shift-click for several), then group:"));
    grouping.add(groupName);
    grouping.add(addToGroup);
    grouping.add(groupStatus);

    JButton filter = new JButton("Filter");
    JButton goBack = new JButton("back");
    goBack.addActionListener(event -> onGoBack.run());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
    actions.add(filter);
    actions.add(goBack);

    JPanel bottom = new JPanel(new BorderLayout());
    bottom.add(grouping, BorderLayout.NORTH);
    bottom.add(actions, BorderLayout.SOUTH);
    add(bottom, BorderLayout.SOUTH);

    model.addListener(() -> showResults(model.getState()));
    groupModel.addListener(() -> showGroupResult(groupModel.getState()));
    filter.addActionListener(event ->
            controller.execute(
                    List.of(),
                    company.getText(),
                    start.year.getText(),
                    start.month.getText(),
                    start.day.getText(),
                    end.year.getText(),
                    end.month.getText(),
                    end.day.getText(),
                    location.getText(),
                    maximum.getText(),
                    minimum.getText(),
                    username));

    addToGroup.addActionListener(event -> {
      ArrayList<Integer> selected = new ArrayList<>();

      for (int row : table.getSelectedRows()) {
        selected.add(shownJobs.get(table.convertRowIndexToModel(row)).id());
      }

      Object name = groupName.getEditor().getItem();

      groupController.execute(
              username,
              name == null ? "" : name.toString(),
              selected);
    });

    groupModel.getState().setUsername(username);
    groupController.viewJobGroups(username);

    // Show every job straight away, before any filters are applied.
    controller.showAllJobs(username);
  }

  private void showResults(JobFilterState state) {
    shownJobs = state.getJobs();
    results.setRowCount(0);

    for (JobFilterViewData job : shownJobs) {
      results.addRow(
              new Object[] {
                      job.title(), job.company(), job.locations(), job.date(), job.salary()
              });
    }

    String count = "Jobs: " + results.getRowCount();

    if (state.getErrorMessage() == null) {
      status.setText(count);
    } else if (shownJobs.isEmpty()) {
      status.setText(state.getErrorMessage());
    } else {
      status.setText(count + " (" + state.getErrorMessage() + ")");
    }
  }

  private void showGroupResult(CreateJobGroupViewModelState state) {
    // Keep whatever the student has typed while refreshing the list of existing groups.
    Object typed = groupName.getEditor().getItem();
    groupName.removeAllItems();

    for (JobGroupViewModelData group : state.getJobGroups()) {
      groupName.addItem(group.getName());
    }

    groupName.getEditor().setItem(typed);

    if (!state.isSuccess()) {
      groupStatus.setText(state.getErrorMessage());
    } else if (state.getGroupName() != null) {
      groupStatus.setText("Saved to group: " + state.getGroupName());
      table.clearSelection();
    } else {
      groupStatus.setText(" ");
    }
  }

  private static JTextField addField(JPanel panel, String name, int columns) {
    JLabel label = new JLabel(name);
    JTextField field = new JTextField(columns);
    label.setLabelFor(field);
    panel.add(label);
    panel.add(field);
    return field;
  }

  private static class DateFields extends JPanel {
    private final JTextField day;
    private final JTextField month;
    private final JTextField year;

    DateFields(String title) {
      super(new FlowLayout(FlowLayout.LEFT));
      setBorder(BorderFactory.createTitledBorder(title));
      day = addField(this, "Day", 2);
      month = addField(this, "Month", 2);
      year = addField(this, "Year", 4);
    }
  }
}