package use_case.task;

import entity.Task;
import java.util.List;

/** An updated task snapshot, or the unchanged snapshot with a user-facing error. */
public interface TaskOutputBoundary {
    void present(List<Task> tasks, String message, boolean clearTitle);
}
