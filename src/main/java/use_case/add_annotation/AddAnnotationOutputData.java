package use_case.add_annotation;

import entity.Annotation;

/**
 * Output data for a successfully added annotation.
 */
public final class AddAnnotationOutputData {
  private final Annotation annotation;

  /**
   * Constructs output data for a newly added annotation.
   *
   * @param annotation the annotation that was added
   */
  public AddAnnotationOutputData(Annotation annotation) {
    this.annotation = annotation;
  }

  /**
   * Returns the annotation that was added.
   *
   * @return the added annotation
   */
  public Annotation getAnnotation() {
    return annotation;
  }
}
