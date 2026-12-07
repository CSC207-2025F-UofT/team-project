package use_case.delete_annotation;

/** Input data for deleting one annotation. */
public final class DeleteAnnotationInputData {
  private final String annotationId;

  /**
   * Creates deletion input.
   *
   * @param id identifier of the annotation to delete
   */
  public DeleteAnnotationInputData(final String id) {
    this.annotationId = id;
  }

  /** Returns the annotation identifier. */
  public String getAnnotationId() {
    return annotationId;
  }
}