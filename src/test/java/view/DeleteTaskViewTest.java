package view;

import data_access.InMemoryTaskDataAccess;
import entity.DifficultyLevel;
import entity.StudentTask;
import entity.StudentTaskFactory;
import interface_adapter.delete_task.DeleteTaskController;
import interface_adapter.delete_task.DeleteTaskPresenter;
import interface_adapter.delete_task.DeleteTaskViewModel;
import org.junit.jupiter.api.Test;
import use_case.delete_task.DeleteTaskInteractor;
import use_case.delete_task.DeleteTaskOutputData;

import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the reusable view using dialog overrides, without opening windows. */
class DeleteTaskViewTest {
    private static final int USER_ID = 4;
    private final StudentTask task = new StudentTaskFactory(1, USER_ID).createStudentTask(
            "Assignment", "", LocalDate.of(2026, 12, 10), 2.0, (byte) 0, DifficultyLevel.AVERAGE);
    private final InMemoryTaskDataAccess dao = new InMemoryTaskDataAccess(List.of(task));
    private final DeleteTaskViewModel model = new DeleteTaskViewModel();
    private final DeleteTaskController controller =
            new DeleteTaskController(new DeleteTaskInteractor(dao, new DeleteTaskPresenter(model)));
    private final TestDeleteTaskView view = new TestDeleteTaskView(controller, model);
    private final List<DeleteTaskOutputData> removedRows = new ArrayList<>();

    @Test
    void cancellationDoesNotSubmitDeleteOrRefreshTheList() {
        view.confirmed = false;
        view.confirmAndDelete(null, USER_ID, task.getUniqueTaskId(), task.getTitle(), removedRows::add);

        assertEquals(1, view.confirmations);
        assertEquals(0, view.resultDialogs);
        assertTrue(removedRows.isEmpty());
        assertSame(task, dao.findById(USER_ID, task.getUniqueTaskId()).orElseThrow());
        assertNull(model.getMessage());
    }

    @Test
    void confirmationDeletesAndRefreshesTheListBeforeShowingSuccess() {
        view.confirmed = true;
        view.confirmAndDelete(null, USER_ID, task.getUniqueTaskId(), task.getTitle(), result -> {
            assertEquals(0, view.resultDialogs);
            removedRows.add(result);
        });

        assertEquals(1, view.confirmations);
        assertEquals(1, view.resultDialogs);
        assertTrue(view.successful);
        assertEquals("Task deleted.", view.message);
        assertTrue(dao.findById(USER_ID, task.getUniqueTaskId()).isEmpty());
        assertEquals(1, removedRows.size());
        assertEquals(task.getUniqueTaskId(), removedRows.get(0).getUniqueTaskId());
        assertEquals(USER_ID, removedRows.get(0).getUniqueUserId());

        controller.delete(task.getUniqueTaskId(), USER_ID);
        assertEquals(1, view.resultDialogs, "The temporary view listener must be removed.");
        assertEquals(1, removedRows.size());
    }

    @Test
    void missingTaskShowsErrorWithoutRefreshingTheList() {
        view.confirmed = true;
        view.confirmAndDelete(null, USER_ID, 999, "Missing", removedRows::add);

        assertEquals(1, view.resultDialogs);
        assertFalse(view.successful);
        assertEquals("Task could not be deleted.", view.message);
        assertTrue(removedRows.isEmpty());
        assertSame(task, dao.findById(USER_ID, task.getUniqueTaskId()).orElseThrow());
    }

    @Test
    void aFailedAttemptAfterSuccessCannotRemoveAnotherRow() {
        view.confirmed = true;
        view.confirmAndDelete(null, USER_ID, task.getUniqueTaskId(), task.getTitle(), removedRows::add);
        view.confirmAndDelete(null, USER_ID, task.getUniqueTaskId(), task.getTitle(), removedRows::add);

        assertEquals(2, view.resultDialogs);
        assertFalse(view.successful);
        assertEquals(1, removedRows.size());
    }

    private static class TestDeleteTaskView extends DeleteTaskView {
        boolean confirmed;
        int confirmations;
        int resultDialogs;
        boolean successful;
        String message;

        TestDeleteTaskView(DeleteTaskController controller, DeleteTaskViewModel model) {
            super(controller, model);
        }

        @Override
        boolean confirmDeletion(Component parent, String title) {
            confirmations++;
            return confirmed;
        }

        @Override
        void showResultMessage(Component parent, String message, boolean successful) {
            resultDialogs++;
            this.message = message;
            this.successful = successful;
        }
    }
}
