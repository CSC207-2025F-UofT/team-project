package data_access;

import entity.Task;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.task.TaskService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFileStoreTest {
    @TempDir
    private Path folder;

    @Test
    void savesEditsCompletionAndDeletionAcrossNewServices() throws Exception {
        Path file = folder.resolve("data/tasks.json");
        TaskService first = new TaskService(new TaskFileStore(file));
        assertFalse(Files.exists(file));
        first.addTask("准备，CSC207");
        first.addTask("Remove this");
        String id = first.getTasks().get(0).getId();
        first.editTask(id, "阅读 \"CA\"");
        first.setCompleted(id, true);
        first.deleteTask(first.getTasks().get(1).getId());

        TaskService reopened = new TaskService(new TaskFileStore(file));
        assertEquals(1, reopened.getTasks().size());
        Task task = reopened.getTasks().get(0);
        assertEquals(id, task.getId());
        assertEquals("阅读 \"CA\"", task.getTitle());
        assertTrue(task.isCompleted());
        reopened.setCompleted(id, false);
        assertFalse(new TaskService(new TaskFileStore(file)).getTasks().get(0).isCompleted());
    }

    @Test
    void malformedDataIsReportedWithoutOverwritingIt() throws Exception {
        Path file = folder.resolve("tasks.json");
        String original = "[{\"id\":\"x\",\"title\":\"bad\",\"completed\":\"false\"}]";
        Files.writeString(file, original);
        assertThrows(IOException.class, () -> new TaskService(new TaskFileStore(file)));
        assertEquals(original, Files.readString(file));
    }
}
