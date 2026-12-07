package adapters.taskbar;

/** What the taskbar shows: a status message or an error, or neither. */
public final class TaskbarState {
    private final String message;
    private final String error;

    public TaskbarState(String message, String error) {
        this.message = message == null ? "" : message;
        this.error = error == null ? "" : error;
    }

    /** A state with nothing to show. */
    public static TaskbarState empty() {
        return new TaskbarState("", "");
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }
}
