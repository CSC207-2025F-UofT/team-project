package view;

import interface_adapter.delete_task.DeleteTaskController;
import interface_adapter.delete_task.DeleteTaskViewModel;
import use_case.delete_task.DeleteTaskOutputData;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Reusable confirmation and result dialogs for deleting a selected task.
 * The main task view supplies the authenticated user's ID and refreshes its lists
 * through the success callback. No deletion request is submitted on cancellation.
 */
public class DeleteTaskView {
    private final DeleteTaskController controller;
    private final DeleteTaskViewModel viewModel;

    public DeleteTaskView(DeleteTaskController controller, DeleteTaskViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
    }

    /**
     * Confirms deletion before submitting the request. The callback runs only
     * after the DAO has successfully deleted the task. The listener is removed
     * after each synchronous request so opening another dialog cannot accumulate listeners.
     *
     * @param parent the component that owns the dialogs
     * @param currentUserId the ID of the signed-in user, not an arbitrary task owner
     * @param selectedTaskId the selected task's ID within that user's list
     * @param title the selected task's title, displayed for confirmation
     * @param onDeleted refreshes the displayed lists with the confirmed deletion result
     */
    public void confirmAndDelete(Component parent, int currentUserId, int selectedTaskId,
                                 String title, Consumer<DeleteTaskOutputData> onDeleted) {
        Objects.requireNonNull(onDeleted, "A deletion callback is required.");
        if (!confirmDeletion(parent, title)) {
            return;
        }

        PropertyChangeListener listener = event -> {
            if (DeleteTaskViewModel.DELETE_RESULT.equals(event.getPropertyName())) {
                DeleteTaskOutputData deletedTask = viewModel.getDeletedTask();
                if (deletedTask != null) {
                    onDeleted.accept(deletedTask);
                }
                showResultMessage(parent, viewModel.getMessage(), deletedTask != null);
            }
        };

        viewModel.addListener(listener);
        try {
            controller.delete(selectedTaskId, currentUserId);
        } finally {
            viewModel.removeListener(listener);
        }
    }

    /** Closing the confirmation or choosing No both cancel deletion. */
    boolean confirmDeletion(Component parent, String title) {
        return JOptionPane.showConfirmDialog(parent,
                "Delete \"" + title + "\"? This action cannot be undone.",
                "Confirm Delete Task", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    void showResultMessage(Component parent, String message, boolean successful) {
        JOptionPane.showMessageDialog(parent, message,
                successful ? "Delete Task" : "Delete Task Failed",
                successful ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
