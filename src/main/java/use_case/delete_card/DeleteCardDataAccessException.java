package use_case.delete_card;

public class DeleteCardDataAccessException extends RuntimeException {
    public DeleteCardDataAccessException(String message) {
        super(message);
    }

    public DeleteCardDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
