package use_case.comments;

public class CommentStorageException extends RuntimeException {
    public CommentStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
