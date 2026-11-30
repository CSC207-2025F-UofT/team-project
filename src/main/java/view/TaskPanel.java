package view;
import entity.Task;
import use_case.task.TaskService;
import javax.swing.*;
import java.awt.*;

public class TaskPanel extends JPanel{
    private final TaskService taskService;
    private final JTextField taskInput;
    private final JPanel taskListPanel;

    public TaskPanel(TaskService taskService) {
        this.taskService = taskService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        JLabel title = new JLabel("My Study Tasks");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        taskInput = new JTextField(20);
        JButton addButton = new JButton("Add Task");

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(5, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        taskListPanel = new JPanel();
        taskListPanel.setLayout(
                new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(taskListPanel), BorderLayout.CENTER);

        addButton.addActionListener(e -> addTask());
        taskInput.addActionListener(e -> addTask());

        refreshTasks();
    }

    private void addTask() {
        try {
            taskService.addTask(taskInput.getText());
            taskInput.setText("");
            refreshTasks();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void refreshTasks() {
        taskListPanel.removeAll();

        for (Task task : taskService.getTasks()) {
            JPanel row = new JPanel(new BorderLayout(5, 5));

            JCheckBox checkBox = new JCheckBox(
                    task.getTitle(), task.isCompleted());

            JButton editButton = new JButton("Edit");
            JButton deleteButton = new JButton("Delete");

            checkBox.addActionListener(e ->
                    taskService.setCompleted(
                            task.getId(), checkBox.isSelected()));

            editButton.addActionListener(e -> editTask(task));

            deleteButton.addActionListener(e -> {
                taskService.deleteTask(task.getId());
                refreshTasks();
            });

            JPanel buttons = new JPanel();
            buttons.add(editButton);
            buttons.add(deleteButton);

            row.add(checkBox, BorderLayout.CENTER);
            row.add(buttons, BorderLayout.EAST);

            row.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE, 45));

            taskListPanel.add(row);
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private void editTask(Task task) {
        String newTitle = JOptionPane.showInputDialog(
                this, "Edit task:", task.getTitle());

        if (newTitle != null) {
            try {
                taskService.editTask(task.getId(), newTitle);
                refreshTasks();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        this, e.getMessage());
            }
        }
    }
}
