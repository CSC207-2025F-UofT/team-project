package use_case.task;
import entity.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskServiceTest {
    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService();
    }

    @Test
    void testAddTask() {
        service.addTask("Study CSC207");
        Task task = service.getTasks().get(0);

        assertEquals("Study CSC207", task.getTitle());
        assertEquals(1, service.getTasks().size());
        assertFalse(task.isCompleted());
    }

    @Test
    void testEditTask() {
        service.addTask("Old title");
        Task task = service.getTasks().get(0);

        service.editTask(task.getId(), "New title");

        assertEquals("New title", service.getTasks().get(0).getTitle());
    }

    @Test
    void testDeleteTask() {
        service.addTask("Study");
        Task task = service.getTasks().get(0);

        service.deleteTask(task.getId());

        assertTrue(service.getTasks().isEmpty());
    }

    @Test
    void testCompleteTask() {
        service.addTask("Study");
        Task task = service.getTasks().get(0);

        service.setCompleted(task.getId(), true);

        assertTrue(service.getTasks().get(0).isCompleted());
    }

    @Test
    void testMarkIncomplete() {
        service.addTask("Study");
        Task task = service.getTasks().get(0);

        service.setCompleted(task.getId(), true);
        service.setCompleted(task.getId(), false);

        assertFalse(task.isCompleted());
    }

    @Test
    void testEmptyTask() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(""));

        assertThrows(IllegalArgumentException.class,
                () -> service.addTask(null));

        assertTrue(service.getTasks().isEmpty());
    }

    @Test
    void testTaskNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deleteTask("invalid-id"));
    }
}
