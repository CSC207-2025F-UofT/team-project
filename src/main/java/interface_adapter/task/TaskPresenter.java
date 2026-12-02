package interface_adapter.task;

import entity.Task;
import java.util.List;
import java.util.concurrent.Executor;
import use_case.task.TaskOutputBoundary;

/** Moves a task result from the worker to its observable UI model. */
public final class TaskPresenter implements TaskOutputBoundary {
    private final TaskViewModel model;
    private final Executor ui;

    public TaskPresenter(TaskViewModel model, Executor ui) {
        this.model = model;
        this.ui = ui;
    }

    @Override
    public void present(List<Task> tasks, String message, boolean clearTitle) {
        ui.execute(() -> model.update(tasks, message, clearTitle));
    }
}
