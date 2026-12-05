package use_case.task;

/** Connects the task rules to the input and output ports. */
public final class TaskInteractor implements TaskInputBoundary {
    private final TaskService tasks;
    private final TaskOutputBoundary output;

    public TaskInteractor(TaskService tasks, TaskOutputBoundary output) {
        this.tasks = tasks;
        this.output = output;
    }

    @Override
    public void load() {
        output.present(tasks.getTasks(), "", false);
    }

    @Override
    public void add(String title) {
        change(() -> tasks.addTask(title), true);
    }

    @Override
    public void edit(String id, String title) {
        change(() -> tasks.editTask(id, title), false);
    }

    @Override
    public void remove(String id) {
        change(() -> tasks.deleteTask(id), false);
    }

    @Override
    public void setCompleted(String id, boolean completed) {
        change(() -> tasks.setCompleted(id, completed), false);
    }

    private void change(Runnable mutation, boolean clearTitle) {
        try {
            mutation.run();
        } catch (IllegalArgumentException | IllegalStateException failure) {
            output.present(tasks.getTasks(), failure.getMessage(), false);
            return;
        }
        output.present(tasks.getTasks(), "", clearTitle);
    }
}
