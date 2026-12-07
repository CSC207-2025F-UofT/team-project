package interface_adapter.add_annotation;

import java.util.Objects;

/**
 * State representing the result of an annotation operation.
 */
public final class AddAnnotationViewModelState {
  /** Status message presented to the user. */
  private final String message;
  /** Whether the annotation operation succeeded. */
  private final boolean success;
  /** ID created by a successful add operation, if any. */
  private final String annotationId;

  /**
   * Constructs an annotation state.
   *
  * @param statusMessage the result message
  * @param operationSucceeded whether the operation succeeded
   */
  public AddAnnotationViewModelState(
      final String statusMessage, final boolean operationSucceeded) {
    this(statusMessage, operationSucceeded, null);
  }

  /** Creates an annotation add state with its saved ID. */
  public AddAnnotationViewModelState(
      final String statusMessage,
      final boolean operationSucceeded,
      final String savedAnnotationId) {
    this.message = statusMessage;
    this.success = operationSucceeded;
    this.annotationId = savedAnnotationId;
  }

  /** @return the status message */
  public String getMessage() {
    return message;
  }

  /** @return whether the operation succeeded */
  public boolean isSuccess() {
    return success;
  }

  /** Returns the ID created by the successful add operation, if any. */
  public String getAnnotationId() {
    return annotationId;
  }

  @Override
  public boolean equals(final Object other) {
    if (!(other instanceof AddAnnotationViewModelState)) {
      return false;
    }
    AddAnnotationViewModelState that = (AddAnnotationViewModelState) other;
    return success == that.success
      && Objects.equals(message, that.message)
      && Objects.equals(annotationId, that.annotationId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(message, success, annotationId);
  }
}
