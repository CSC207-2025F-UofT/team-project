package interface_adapter.ManageWatchlist;

/**
 * What the "Add to Watchlist" / "Remove" buttons need to show after a click.
 */
public class ManageWatchlistState {
    private String message = "";
    private boolean success;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
