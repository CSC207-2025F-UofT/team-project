package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassificationTest {
    private final Classification<StudentTask, TaskCompletion> classification =
            new StudentTaskCompletionClassification(List.of());

    @Test
    void initializesDistinctEmptyGroupsForEveryStatus() {
        assertNotNull(classification.getTasks(TaskCompletion.INCOMPLETE));
        assertNotNull(classification.getTasks(TaskCompletion.COMPLETED));
        assertTrue(classification.getTasks(TaskCompletion.INCOMPLETE).isEmpty());
        assertTrue(classification.getTasks(TaskCompletion.COMPLETED).isEmpty());
        assertNotSame(classification.getTasks(TaskCompletion.INCOMPLETE),
                classification.getTasks(TaskCompletion.COMPLETED));
    }

    @Test
    void setTasksCopiesMembershipAndKeepsTaskReferences() {
        StudentTask task = new StudentTask(1, 7, "Task", "", LocalDate.of(2026, 12, 10));
        List<StudentTask> source = new ArrayList<>(List.of(task));
        classification.setTasks(TaskCompletion.INCOMPLETE, source);
        source.clear();
        task.setTitle("Edited");

        assertEquals(List.of(task), classification.getTasks(TaskCompletion.INCOMPLETE));
        assertEquals("Edited", classification.getTasks(TaskCompletion.INCOMPLETE).get(0).getTitle());
        assertTrue(classification.getTasks(TaskCompletion.COMPLETED).isEmpty());
    }

    @Test
    void getTasksExposesMutableGroupAndReplacementCanClearIt() {
        StudentTask task = new StudentTask(1, 7, "Task", "", LocalDate.of(2026, 12, 10));
        classification.getTasks(TaskCompletion.INCOMPLETE).add(task);
        assertEquals(List.of(task), classification.getTasks(TaskCompletion.INCOMPLETE));
        classification.setTasks(TaskCompletion.INCOMPLETE, List.of());
        assertTrue(classification.getTasks(TaskCompletion.INCOMPLETE).isEmpty());
    }

    @Test
    void rejectedNullReplacementLeavesExistingGroupUnchanged() {
        StudentTask task = new StudentTask(1, 7, "Task", "", LocalDate.of(2026, 12, 10));
        classification.setTasks(TaskCompletion.INCOMPLETE, List.of(task));
        assertThrows(NullPointerException.class,
                () -> classification.setTasks(TaskCompletion.INCOMPLETE, null));
        assertEquals(List.of(task), classification.getTasks(TaskCompletion.INCOMPLETE));
    }
}
