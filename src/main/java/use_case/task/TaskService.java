package use_case.task;
import entity.Task;
import java.util.ArrayList;
import java.util.List;

public class TaskService {
    private final List<Task> tasks = new ArrayList<>();

    public void addTask(String title) {
        Task task = new Task(title);
        tasks.add(task);
    }

    public void editTask(String id, String newTitle) {
        findTask(id).setTitle(newTitle);
    }

    public void deleteTask(String id) {
        Task task = findTask(id);
        tasks.remove(task);
    }

    public void setCompleted(String id, boolean completed) {
        findTask(id).setCompleted(completed);
    }

    public List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    private Task findTask(String id) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                return task;
            }
        }
        throw new IllegalArgumentException("Task not found.");
    }
}
