package view;

import entity.Task;
import interface_adapter.task.TaskController;
import interface_adapter.task.TaskViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Displays study tasks; all actions go through the task controller. */
public final class TaskPanel extends JPanel implements AutoCloseable {
    private static final long serialVersionUID = 1L;

    private final TaskController controller;
    private final TaskViewModel model;
    private final JTextField input = new JTextField(22);
    private final JButton add = new JButton("Add task");
    private final JLabel status = new JLabel(" ");
    private final JPanel rows = new JPanel();
    private final List<AbstractButton> rowControls = new ArrayList<>();
    private boolean busy;

    public TaskPanel(TaskController controller, TaskViewModel model) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        this.model = model;
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel heading = new JPanel(new BorderLayout(6, 4));
        JPanel entry = new JPanel(new BorderLayout(8, 0));
        JLabel title = new JLabel("Task:");
        title.setLabelFor(input);
        input.setName("task-input");
        add.setName("task-add");
        status.setName("task-status");
        entry.add(title, BorderLayout.WEST);
        entry.add(input, BorderLayout.CENTER);
        entry.add(add, BorderLayout.EAST);
        heading.add(entry, BorderLayout.NORTH);
        heading.add(status, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);

        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        add(new JScrollPane(rows), BorderLayout.CENTER);
        input.addActionListener(event -> addTask());
        add.addActionListener(event -> addTask());
        model.setListener(this::render);
        render();
    }

    public void load() {
        setBusy(true);
        status.setText("Loading tasks…");
        controller.load();
    }

    private void addTask() {
        String title = input.getText();
        save(() -> controller.add(title));
    }

    private void save(Runnable action) {
        if (!busy) {
            setBusy(true);
            status.setText("Saving tasks…");
            action.run();
        }
    }

    private void render() {
        rows.removeAll();
        rowControls.clear();
        for (Task task : model.getTasks()) {
            rows.add(row(task));
        }
        if (model.getTasks().isEmpty()) {
            rows.add(new JLabel("No study tasks yet."));
        }
        if (model.shouldClearTitle()) {
            input.setText("");
        }
        status.setText(model.getMessage().isEmpty() ? " " : model.getMessage());
        setBusy(false);
        rows.revalidate();
        rows.repaint();
    }

    private JPanel row(Task task) {
        JPanel row = new JPanel(new BorderLayout(6, 3));
        JCheckBox complete = new JCheckBox(task.getTitle(), task.isCompleted());
        complete.setName("task-completed");
        JButton edit = new JButton("Edit");
        JButton remove = new JButton("Delete");
        complete.addActionListener(event -> {
            boolean selected = complete.isSelected();
            save(() -> controller.setCompleted(task.getId(), selected));
        });
        edit.addActionListener(event -> {
            String title = JOptionPane.showInputDialog(this, "Task title:", task.getTitle());
            if (title != null) {
                save(() -> controller.edit(task.getId(), title));
            }
        });
        remove.addActionListener(event -> save(() -> controller.remove(task.getId())));

        rowControls.add(complete);
        rowControls.add(edit);
        rowControls.add(remove);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 2));
        actions.add(edit);
        actions.add(remove);
        row.add(complete, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return row;
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        add.setEnabled(!busy);
        input.setEnabled(!busy);
        for (AbstractButton button : rowControls) {
            button.setEnabled(!busy);
        }
    }

    @Override
    public void close() {
        model.setListener(null);
        setBusy(true);
    }
}
