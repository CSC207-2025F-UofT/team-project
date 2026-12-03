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

  /**
   * Constructs an annotation state.
   *
  * @param statusMessage the result message
  * @param operationSucceeded whether the operation succeeded
   */
  public AddAnnotationViewModelState(
      final String statusMessage, final boolean operationSucceeded) {
    this.message = statusMessage;
    this.success = operationSucceeded;
  }

  /** @return the status message */
  public String getMessage() {
    return message;
  }

  /** @return whether the operation succeeded */
  public boolean isSuccess() {
    return success;
  }

  @Override
  public boolean equals(final Object other) {
    if (!(other instanceof AddAnnotationViewModelState)) {
      return false;
    }
    AddAnnotationViewModelState that = (AddAnnotationViewModelState) other;
    return success == that.success && Objects.equals(message, that.message);
  }

  @Override
  public int hashCode() {
    return Objects.hash(message, success);
  }
}
