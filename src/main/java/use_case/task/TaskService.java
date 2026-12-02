package use_case.task;

import entity.Task;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Updates the saved task list before publishing the change in memory. */
public class TaskService {
    private final TaskStorage storage;
    private List<Task> tasks;

    /** In-memory mode for tests and an explicitly labelled temporary session. */
    public TaskService() {
        storage = null;
        tasks = new ArrayList<>();
    }

    public TaskService(TaskStorage storage) throws IOException {
        this.storage = Objects.requireNonNull(storage);
        tasks = copies(storage.load());
    }

    public void addTask(String title) {
        List<Task> next = copies(tasks);
        next.add(new Task(title));
        apply(next);
    }

    public void editTask(String id, String newTitle) {
        List<Task> next = copies(tasks);
        find(next, id).setTitle(newTitle);
        apply(next);
    }

    public void deleteTask(String id) {
        List<Task> next = copies(tasks);
        next.remove(find(next, id));
        apply(next);
    }

    public void setCompleted(String id, boolean completed) {
        List<Task> next = copies(tasks);
        find(next, id).setCompleted(completed);
        apply(next);
    }

    public List<Task> getTasks() {
        return copies(tasks);
    }

    private void apply(List<Task> next) {
        if (storage != null) {
            try {
                storage.save(List.copyOf(next));
            } catch (IOException failure) {
                throw new IllegalStateException("Could not save tasks. The task list was not changed.", failure);
            }
        }
        tasks = next;
    }

    private static List<Task> copies(List<Task> source) {
        List<Task> result = new ArrayList<>(source.size());
        for (Task task : source) {
            result.add(new Task(task.getId(), task.getTitle(), task.isCompleted()));
        }
        return result;
    }

    private static Task find(List<Task> list, String id) {
        for (Task task : list) {
            if (task.getId().equals(id)) {
                return task;
            }
        }
        throw new IllegalArgumentException("Task not found.");
    }
}
