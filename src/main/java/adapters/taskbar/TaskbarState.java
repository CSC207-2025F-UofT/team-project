package adapters.taskbar;

/**
 * What the taskbar shows: the logged-in user's name, and a status message or an error, or
 * neither.
 */
public final class TaskbarState {
    private final String username;
    private final String message;
    private final String error;

    public TaskbarState(String username, String message, String error) {
        this.username = username == null ? "" : username;
        this.message = message == null ? "" : message;
        this.error = error == null ? "" : error;
    }

    /** A state with nothing to show, for when no one is logged in. */
    public static TaskbarState empty() {
        return new TaskbarState("", "", "");
    }

    /** The same user, with a new message and error in place of the old ones. */
    public TaskbarState withStatus(String message, String error) {
        return new TaskbarState(username, message, error);
    }

    public String getUsername() {
        return username;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }
}
