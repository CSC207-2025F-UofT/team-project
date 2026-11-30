package view;

import entity.DifficultyLevel;
import interface_adapter.edit_task.EditTaskController;
import interface_adapter.edit_task.EditTaskViewModel;
import interface_adapter.create_task.CreateTaskController;
import interface_adapter.create_task.CreateTaskViewModel;
import use_case.create_task.CreateTaskOutputData;
import use_case.delete_task.DeleteTaskOutputData;
import use_case.edit_task.EditTaskOutputData;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// TODO: Connect task editing and deletion to the main window. Reuse EditTaskView.open(...)
//  and DeleteTaskView.confirmAndDelete(...), passing the selected task and the signed-in user's ID.
//  After successful edits or deletion, refresh both lists with their sorting and filtering rules.
//  Once the main window supplies these flows, remove this temporary TaskListView.

/**
 * This is a temporary task list for exercising the Edit and Delete Task use cases.
 *
 * <p>The main view can reuse the selection listener and the Edit Task button handler below.
 * Enable editing when the user selects a task, then pass that task and the signed-in user's ID
 * to {@code EditTaskView.open(...)}. A successful save returns the updated task so the main
 * view can refresh its list. Cancelling returns an empty result and preserves the original row.
 * Deletion uses the reusable DeleteTaskView and removes the row only upon successful deletion.
 *
 * <p>Once the main view provides this flow, remove this panel and its sample-list wiring
 * from {@code AppBuilder}.
 */
public class TaskListView extends JPanel {
    public TaskListView(int currentUserId, List<EditTaskOutputData> tasks,
                        EditTaskController editController, EditTaskViewModel editViewModel, CreateTaskController createController,
                        CreateTaskViewModel createViewModel, DeleteTaskView deleteTaskView) {

        super(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        DefaultListModel<EditTaskOutputData> model = new DefaultListModel<>();
        tasks.stream().filter(task -> task.getUniqueUserId() == currentUserId).forEach(model::addElement);
        JList<EditTaskOutputData> list = createList(model);

        JLabel heading = new JLabel("My tasks");
        heading.setLabelFor(list);
        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);

        JButton create = new JButton("Create Task");
        create.addActionListener(event ->
                CreateTaskView.open(this, currentUserId, createController, createViewModel)
                        .ifPresent(created -> model.addElement(toListItem(currentUserId, created)))
        );

        JButton edit = new JButton("Edit Task");
        JButton delete = new JButton("Delete Task");
        edit.setEnabled(false);
        delete.setEnabled(false);
        list.addListSelectionListener(event -> {
            boolean selected = !list.isSelectionEmpty();
            edit.setEnabled(selected);
            delete.setEnabled(selected);
        });
        edit.addActionListener(event -> {
            int index = list.getSelectedIndex();
            if (index >= 0) {
                EditTaskView.open(this, currentUserId, model.get(index), editController, editViewModel)
                        .ifPresent(saved -> model.set(index, saved));
            }
        });
        delete.addActionListener(event -> {
            EditTaskOutputData selected = list.getSelectedValue();
            if (selected != null) {
                deleteTaskView.confirmAndDelete(this, currentUserId, selected.getUniqueTaskId(),
                        selected.getTitle(), deleted -> removeDeletedRow(model, deleted));
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(edit);
        actions.add(delete);
        actions.add(create);
        add(actions, BorderLayout.SOUTH);
    }

    /** Removes the exact deleted task without relying on a possibly changed selection index. */
    private static void removeDeletedRow(DefaultListModel<EditTaskOutputData> model,
                                         DeleteTaskOutputData deleted) {
        for (int i = 0; i < model.size(); i++) {
            EditTaskOutputData row = model.get(i);
            if (row.getUniqueTaskId() == deleted.getUniqueTaskId()
                    && row.getUniqueUserId() == deleted.getUniqueUserId()) {
                model.remove(i);
                return;
            }
        }
    }

    /**
     * Creates the list
     */
    private static JList<EditTaskOutputData> createList(DefaultListModel<EditTaskOutputData> model) {
        JList<EditTaskOutputData> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(6);
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.putClientProperty("html.disable", true);
        list.setCellRenderer((source, task, index, selected, focus) -> {
            String title = task.getTitle().isEmpty() ? "(Untitled)" : task.getTitle();
            String text = String.format("%s   ·   %s   ·   %d%%", title, task.getDeadline(), task.getCompletionProgress());
            return renderer.getListCellRendererComponent(source, text, index, selected, focus);
        });
        return list;
    }

    private static EditTaskOutputData toListItem(int userId, CreateTaskOutputData created) {
        DifficultyLevel difficulty;
        String displayName = created.getDifficultyDisplayName();
        switch (displayName == null ? "" : displayName.toLowerCase()) {
            case "easy":
                difficulty = DifficultyLevel.EASY;
                break;
            case "difficult":
            case "hard":
                difficulty = DifficultyLevel.DIFFICULT;
                break;
            default:
                difficulty = DifficultyLevel.AVERAGE;
                break;
        }
        return new EditTaskOutputData(
                created.getTaskId(),
                userId,
                created.getTitle(),
                created.getDescription(),
                created.getDeadline(),
                created.getEstimatedHours(),
                created.getCompletionProgress(),
                difficulty
        );
    }
}
