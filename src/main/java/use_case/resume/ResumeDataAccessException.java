package use_case.resume;

/**
 * Signals that saved resumes could not be read or written. Data access classes throw a subclass
 * of this so the resume interactors can report the problem without depending on storage details.
 */
public class ResumeDataAccessException extends RuntimeException {

  /**
   * Creates the exception with a message that is safe to show to the student.
   *
   * @param message what went wrong
   */
  public ResumeDataAccessException(String message) {
    super(message);
  }

  /**
   * Creates the exception and keeps the underlying cause for diagnostics.
   *
   * @param message what went wrong
   * @param cause the underlying failure
   */
  public ResumeDataAccessException(String message, Throwable cause) {
    super(message, cause);
  }
}
