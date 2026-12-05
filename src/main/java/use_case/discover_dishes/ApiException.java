package use_case.discover_dishes;

/** Reports a recipe-service failure to the caller while preserving its cause. */
public class ApiException extends RuntimeException {
    /**
     * Wraps the underlying failure with a recipe-service error message.
     *
     * @param message message describing the failure
     * @param exception underlying service or data failure
     */
    public ApiException(String message, Throwable exception) {
        super(message, exception);
    }
}
