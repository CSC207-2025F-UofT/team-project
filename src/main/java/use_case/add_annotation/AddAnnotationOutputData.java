package use_case.add_annotation;

/**
 * Output data for a successfully added annotation.
 */
public final class AddAnnotationOutputData {
  private final String annotationId;

  /**
   * Constructs output data for a newly added annotation.
   *
   * @param annotationId the ID of the annotation that was added
   */
  public AddAnnotationOutputData(String annotationId) {
    this.annotationId = annotationId;
  }

  /**
   * Returns the ID of the annotation that was added.
   *
   * @return the added annotation ID
   */
  public String getAnnotationId() {
    return annotationId;
  }
}
