package use_case.find_restaurants;

/** Thrown when a map or places service fails. */
public class GatewayException extends Exception {
    /** Why the service failed. */
    public enum Reason {
        TIMEOUT,
        SERVER_BUSY,
        OTHER
    }

    private final Reason reason;

    /**
     * Creates the exception with reason OTHER.
     *
     * @param message what went wrong
     * @param cause the underlying error, or null
     */
    public GatewayException(String message, Throwable cause) {
        this(Reason.OTHER, message, cause);
    }

    /**
     * Creates the exception.
     *
     * @param reason why the service failed
     * @param message what went wrong
     * @param cause the underlying error, or null
     */
    public GatewayException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
