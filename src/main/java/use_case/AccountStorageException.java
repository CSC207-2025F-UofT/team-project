package use_case;

/**
 * A storage failure which account use cases can translate into a user-facing error.
 */
public class AccountStorageException extends RuntimeException {
    public AccountStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
