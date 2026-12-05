package use_case.find_restaurants;

public class GatewayException extends Exception {
    public enum Reason {
        TIMEOUT,
        SERVER_BUSY,
        OTHER
    }

    private final Reason reason;

    public GatewayException(String message, Throwable cause) {
        this(Reason.OTHER, message, cause);
    }

    public GatewayException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
