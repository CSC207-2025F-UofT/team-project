package adapters.controller;

/** An outbound request could not be handed to the connection. */
public class CastDeliveryException extends RuntimeException {
    public CastDeliveryException(Throwable cause) {
        super("The cast could not be sent. Reconnect to refresh the match.", cause);
    }
}
