package data_access;

/**
 * Thrown when the recipe database cannot be read or written, for example when
 * the folder for the database file does not exist.
 *
 * <p>Unchecked on purpose: it wraps {@link java.sql.SQLException}, so the
 * use-case interfaces never have to mention SQL.</p>
 */
public class RecipeStorageException extends RuntimeException {

  /**
   * Creates the exception.
   *
   * @param message what the DAO was trying to do when it failed
   * @param cause   the SQLException that stopped it
   */
  public RecipeStorageException(String message, Throwable cause) {
    super(message, cause);
  }
}
