package use_case.task;

import entity.Task;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskInteractorTest {
    @Test
    void reportsFailedSaveAndKeepsOldState() throws Exception {
        TaskStorage store = new TaskStorage() {
            @Override
            public List<Task> load() {
                return List.of(new Task("stable", "Keep me", false));
            }

            @Override
            public void save(List<Task> tasks) throws IOException {
                throw new IOException("disk unavailable");
            }
        };
        TaskService service = new TaskService(store);
        AtomicReference<String> message = new AtomicReference<>();
        AtomicInteger updates = new AtomicInteger();
        TaskInteractor interactor = new TaskInteractor(service, (tasks, status, clearTitle) -> {
            updates.incrementAndGet();
            message.set(status);
            assertEquals("Keep me", tasks.get(0).getTitle());
            assertFalse(clearTitle);
        });
        interactor.edit("stable", "A changed title");
        assertEquals(1, updates.get());
        assertTrue(message.get().contains("Could not save"));
        assertEquals("Keep me", service.getTasks().get(0).getTitle());
    }

    @Test
    void taskSnapshotCannotChangeServiceState() {
        TaskService service = new TaskService();
        service.addTask("Original");
        Task copy = service.getTasks().get(0);
        copy.setTitle("Unwanted change");
        copy.setCompleted(true);
        assertEquals("Original", service.getTasks().get(0).getTitle());
        assertFalse(service.getTasks().get(0).isCompleted());
    }
}
