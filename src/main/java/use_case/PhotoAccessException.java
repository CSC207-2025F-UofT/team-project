package use_case;

public class PhotoAccessException extends RuntimeException {
    public PhotoAccessException(String message) {
        super(message);
    }

    public PhotoAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
