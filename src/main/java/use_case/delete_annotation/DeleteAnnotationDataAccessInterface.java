package use_case.delete_annotation;

/** Persistence operations required to delete an annotation. */
public interface DeleteAnnotationDataAccessInterface {
  /**
   * Deletes an annotation by identifier.
   *
   * @param annotationId identifier of the annotation
   */
  void deleteById(String annotationId);
}