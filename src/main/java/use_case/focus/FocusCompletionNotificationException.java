package use_case.focus;

/** The session was saved; delivery to Luna can be recovered separately. */
public final class FocusCompletionNotificationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public FocusCompletionNotificationException(Throwable cause) {
        super("Focus session saved, but Luna notification must be retried.", cause);
    }
}
