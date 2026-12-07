package use_case.delete_annotation;

/** Output data for a successfully deleted annotation. */
public final class DeleteAnnotationOutputData {
  private final String annotationId;

  /**
   * Creates deletion result data.
   *
   * @param id identifier of the deleted annotation
   */
  public DeleteAnnotationOutputData(final String id) {
    this.annotationId = id;
  }

  /** Returns the identifier of the deleted annotation. */
  public String getAnnotationId() {
    return annotationId;
  }
}