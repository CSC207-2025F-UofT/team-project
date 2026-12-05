package interface_adapter.task;

import java.util.concurrent.Executor;
import use_case.task.TaskInputBoundary;

/** Sends user actions to the task worker instead of writing files on the Swing thread. */
public final class TaskController {
    private final TaskInputBoundary input;
    private final Executor worker;

    public TaskController(TaskInputBoundary input, Executor worker) {
        this.input = input;
        this.worker = worker;
    }

    public void load() {
        worker.execute(input::load);
    }

    public void add(String title) {
        worker.execute(() -> input.add(title));
    }

    public void edit(String id, String title) {
        worker.execute(() -> input.edit(id, title));
    }

    public void remove(String id) {
        worker.execute(() -> input.remove(id));
    }

    public void setCompleted(String id, boolean completed) {
        worker.execute(() -> input.setCompleted(id, completed));
    }
}
