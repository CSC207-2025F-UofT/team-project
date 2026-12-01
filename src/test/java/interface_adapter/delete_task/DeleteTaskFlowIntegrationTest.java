package interface_adapter.delete_task;

import data_access.InMemoryTaskDataAccess;
import entity.DifficultyLevel;
import entity.StudentTask;
import entity.StudentTaskFactory;
import org.junit.jupiter.api.Test;
import use_case.delete_task.DeleteTaskInteractor;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Verifies the complete controller-to-view-model chain and the shared Edit/Delete store. */
class DeleteTaskFlowIntegrationTest {
    @Test
    void publishesSuccessAndRepeatedFailuresWithoutStaleResults() {
        int userId = 7;
        StudentTask task = new StudentTaskFactory(1, userId).createStudentTask(
                "Assignment", "", LocalDate.of(2026, 12, 10), 4.0, (byte) 20, DifficultyLevel.AVERAGE);
        InMemoryTaskDataAccess dao = new InMemoryTaskDataAccess(List.of(task));
        DeleteTaskViewModel viewModel = new DeleteTaskViewModel();
        DeleteTaskController controller = new DeleteTaskController(
                new DeleteTaskInteractor(dao, new DeleteTaskPresenter(viewModel)));
        AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(event -> {
            assertEquals(DeleteTaskViewModel.DELETE_RESULT, event.getPropertyName());
            notifications.incrementAndGet();
        });

        controller.delete(task.getUniqueTaskId(), userId);

        assertTrue(dao.findById(userId, task.getUniqueTaskId()).isEmpty());
        assertFalse(dao.update(task), "Editing the deleted task must not resurrect it.");
        assertNotNull(viewModel.getDeletedTask());
        assertEquals(task.getUniqueTaskId(), viewModel.getDeletedTask().getUniqueTaskId());
        assertEquals(userId, viewModel.getDeletedTask().getUniqueUserId());
        assertEquals("Task deleted.", viewModel.getMessage());
        assertEquals(1, notifications.get());

        controller.delete(task.getUniqueTaskId(), userId);
        controller.delete(task.getUniqueTaskId(), userId);
        assertNull(viewModel.getDeletedTask());
        assertEquals("Task could not be deleted.", viewModel.getMessage());
        assertEquals(3, notifications.get());
    }
}
