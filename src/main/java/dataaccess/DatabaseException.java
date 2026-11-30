package dataaccess;

/**
 * Thrown when the database can't be opened, read or written.
 *
 * <p>It isn't an {@link IllegalStateException}, because sign-up reads that one as "this
 * username is taken".
 */
public class DatabaseException extends RuntimeException {

  /**
   * Creates the exception.
   *
   * @param message what couldn't be done
   */
  public DatabaseException(String message) {
    super(message);
  }

  /**
   * Creates the exception for a failure underneath.
   *
   * @param message what couldn't be done
   * @param cause the failure underneath
   */
  public DatabaseException(String message, Throwable cause) {
    super(message, cause);
  }
}
