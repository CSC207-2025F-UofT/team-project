package entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TaskTest {
    @Test
    void testCreateTask() {
        Task task = new Task("Study CSC207");

        assertNotNull(task.getId());
        assertEquals("Study CSC207", task.getTitle());
        assertFalse(task.isCompleted());
    }

    @Test
    void testUniqueId() {
        Task task1 = new Task("Study");
        Task task2 = new Task("Study");

        assertNotEquals(task1.getId(), task2.getId());
    }

    @Test
    void testConstructorWithExistingData() {
        Task task = new Task("task1", "Study", true);

        assertEquals("task1", task.getId());
        assertEquals("Study", task.getTitle());
        assertTrue(task.isCompleted());
    }

    @Test
    void testSetTitle() {
        Task task = new Task("Old title");

        task.setTitle("New title");

        assertEquals("New title", task.getTitle());
    }

    @Test
    void testSetCompleted() {
        Task task = new Task("Study");

        task.setCompleted(true);
        assertTrue(task.isCompleted());

        task.setCompleted(false);
        assertFalse(task.isCompleted());
    }

    @Test
    void testEmptyTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task(""));
    }

    @Test
    void testNullTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> new Task(null));
    }

    @Test
    void testInvalidTitleUpdate() {
        Task task = new Task("Study");

        assertThrows(IllegalArgumentException.class,
                () -> task.setTitle(""));

        assertEquals("Study", task.getTitle());
    }
}
