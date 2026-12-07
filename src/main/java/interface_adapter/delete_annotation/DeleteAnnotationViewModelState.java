package interface_adapter.delete_annotation;

/** Immutable result of a delete annotation request. */
public final class DeleteAnnotationViewModelState {
  private final boolean success;
  private final String message;
  private final String deletedAnnotationId;

  /**
   * Creates deletion state.
   *
   * @param operationSucceeded whether deletion succeeded
   * @param statusMessage result message
   * @param annotationId deleted ID, or null on failure
   */
  public DeleteAnnotationViewModelState(
      final boolean operationSucceeded,
      final String statusMessage,
      final String annotationId) {
    this.success = operationSucceeded;
    this.message = statusMessage;
    this.deletedAnnotationId = annotationId;
  }

  /** Returns whether the deletion succeeded. */
  public boolean isSuccess() {
    return success;
  }

  /** Returns the result message. */
  public String getMessage() {
    return message;
  }

  /** Returns the deleted annotation ID, or null on failure. */
  public String getDeletedAnnotationId() {
    return deletedAnnotationId;
  }
}