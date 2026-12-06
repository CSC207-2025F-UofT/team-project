package data_visualizer_app.interface_adapter.export;

/**
 * Represents the state of the Export view.
 * Holds the result message and success status.
 */
public class SaveDataState {

    /** The message to display to the user. */
    private final String message;

    /** Whether the export operation was successful. */
    private final boolean success;

    /**
     * Constructs an empty state (default failure/initial state).
     */
    public SaveDataState() {
        this.message = "";
        this.success = false;
    }

    /**
     * Constructs a state with the specified message and success flag.
     *
     * @param message the message to display
     * @param success whether the operation was successful
     */
    public SaveDataState(String message, boolean success) {
        this.message = message;
        this.success = success;
    }

    /**
     * Gets the result message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Checks if the operation was successful.
     *
     * @return true if successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }
}
