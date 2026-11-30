package use_case.add_annotation;

/**
 * Output data for a successfully added annotation.
 */
public final class AddAnnotationOutputData {
  /** Identifier of the newly saved annotation. */
  private final String annotationId;

  /**
   * Constructs output data for a newly added annotation.
   *
  * @param savedAnnotationId the ID of the annotation that was added
   */
  public AddAnnotationOutputData(final String savedAnnotationId) {
    this.annotationId = savedAnnotationId;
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
