package interface_adapter.ManageWatchlist;

/**
 * What the "Add to Watchlist" / "Remove" buttons need to show after a click.
 */
public final class ManageWatchlistState {

    /** The confirmation or error message. */
    private String message = "";

    /** Whether the watchlist operation was successful. */
    private boolean success;

    /**
     * Returns the message.
     *
     * @return the current message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Updates the message.
     *
     * @param newMessage the new message
     */
    public void setMessage(final String newMessage) {
        this.message = newMessage;
    }

    /**
     * Returns whether the operation was successful.
     *
     * @return true if the operation was successful
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Updates the success status.
     *
     * @param newSuccess the new success status
     */
    public void setSuccess(final boolean newSuccess) {
        this.success = newSuccess;
    }
}
