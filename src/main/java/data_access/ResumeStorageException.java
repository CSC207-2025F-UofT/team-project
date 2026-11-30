package data_access;

/** A resume could not be saved, read or deleted. */
public final class ResumeStorageException extends RuntimeException {

  /**
   * Describes a recoverable storage condition to the caller.
   *
   * @param message what went wrong, suitable for showing to the student
   */
  public ResumeStorageException(String message) {
    super(message);
  }

  /**
   * Retains the underlying diagnostic cause for a read, write or delete failure.
   *
   * @param message what went wrong, suitable for showing to the student
   * @param cause the underlying exception that caused the failure
   */
  public ResumeStorageException(String message, Throwable cause) {
    super(message, cause);
  }
}