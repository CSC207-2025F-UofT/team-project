package view;

import interface_adapter.monitoring.MonitoringController;
import interface_adapter.monitoring.MonitoringViewModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class MonitoringView extends JPanel implements PropertyChangeListener{
    private static final int TOP_TASK_COUNT = 3;
    private final MonitoringViewModel monitoringViewModel;
    private final MonitoringController monitoringController;
    private final int uniqueUserId;
    private final DefaultTableModel overdueTableModel;
    private final DefaultTableModel upcomingTableModel;
    private final JLabel errorLabel = new JLabel();
    private final JTextArea suggestionArea = new JTextArea();

    public MonitoringView(MonitoringController monitoringController, MonitoringViewModel monitoringViewModel,
                          int uniqueUserId) {
        this.monitoringController = monitoringController;
        this.monitoringViewModel = monitoringViewModel;
        this.uniqueUserId = uniqueUserId;

        monitoringViewModel.addListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Deadline Rescue");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(titleLabel, BorderLayout.NORTH);

        overdueTableModel = createTableModel();
        upcomingTableModel = createTableModel();

        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 15));

        contentPanel.add(createTaskSection("Overdue", overdueTableModel));
        contentPanel.add(createTaskSection("Upcoming — Top 3", upcomingTableModel));
        add(contentPanel, BorderLayout.CENTER);

        suggestionArea.setEditable(false);
        suggestionArea.setLineWrap(true);
        suggestionArea.setWrapStyleWord(true);
        suggestionArea.setBorder(BorderFactory.createTitledBorder("Suggestion"));
        add(new JScrollPane(suggestionArea), BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        errorLabel.setForeground(Color.RED);
        bottomPanel.add(errorLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> monitoringController.execute(uniqueUserId));

        JButton viewAllTasksButton = new JButton("View all tasks");
        viewAllTasksButton.addActionListener(event -> System.out.println("Open all tasks page."));

        JButton addNewTaskButton = new JButton("Add new task");
        addNewTaskButton.addActionListener(event -> System.out.println("Open create task page."));

        buttonPanel.add(viewAllTasksButton);
        buttonPanel.add(addNewTaskButton);
        buttonPanel.add(refreshButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(new String[]{"Title", "Completion", "Deadline", "Warning"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createTaskSection(String sectionTitle, DefaultTableModel tableModel) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));

        JLabel sectionLabel = new JLabel(sectionTitle);
        sectionLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JTable taskTable = new JTable(tableModel);
        taskTable.setRowHeight(28);

        panel.add(sectionLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);

        return panel;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (SwingUtilities.isEventDispatchThread()) {
            updateView();
        }
        else {
            SwingUtilities.invokeLater(this::updateView);
        }
    }

    private void updateView() {
        overdueTableModel.setRowCount(0);
        upcomingTableModel.setRowCount(0);

        errorLabel.setText(monitoringViewModel.getErrorMessage());
        suggestionArea.setText(monitoringViewModel.getAiSuggestion());

        int upcomingTaskCount = 0;

        for (MonitoringViewModel.MonitoringTaskRow task : monitoringViewModel.getTaskRows()) {

            String warning = "";

            if (task.getHolidayName() != null) {
                warning = "PUBLIC HOLIDAY: " + task.getHolidayName();
            }

            Object[] row = {task.getTitle(), task.getCompletionProgress() + "%", task.getDeadline(), warning};

            if (task.isOverdue()) {
                overdueTableModel.addRow(row);
            }
            else if (upcomingTaskCount < TOP_TASK_COUNT) {
                upcomingTableModel.addRow(row);
                upcomingTaskCount++;
            }
        }
    }

    public void loadTasks() {
        monitoringController.execute(uniqueUserId);
    }
}
