package interface_adapter.task;

import entity.Task;
import java.util.List;

/** Latest task presentation, published and read on the UI thread. */
public final class TaskViewModel {
    private List<Task> tasks = List.of();
    private String message = "";
    private boolean clearTitle;
    private Runnable listener;

    public void setListener(Runnable listener) {
        this.listener = listener;
    }

    void update(List<Task> nextTasks, String nextMessage, boolean clearTitle) {
        tasks = List.copyOf(nextTasks);
        message = nextMessage;
        this.clearTitle = clearTitle;
        if (listener != null) {
            listener.run();
        }
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public String getMessage() {
        return message;
    }

    public boolean shouldClearTitle() {
        return clearTitle;
    }
}
