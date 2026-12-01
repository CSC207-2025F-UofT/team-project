package interface_adapter.delete_task;

import use_case.delete_task.DeleteTaskOutputData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Publishes every deletion result, including consecutive identical errors. */
public class DeleteTaskViewModel {
    public static final String DELETE_RESULT = "deleteResult";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private DeleteTaskOutputData deletedTask;
    private String message;

    public DeleteTaskOutputData getDeletedTask() {
        return deletedTask;
    }

    public String getMessage() {
        return message;
    }

    void publish(DeleteTaskOutputData task, String message) {
        deletedTask = task;
        this.message = message;
        changes.firePropertyChange(DELETE_RESULT, null, message);
    }

    public void addListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void removeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener(listener);
    }
}
