package use_case.delete_annotation;

/** Input boundary for deleting annotations. */
public interface DeleteAnnotationInputBoundary {
  /**
   * Deletes the requested annotation.
   *
   * @param inputData annotation identifier to delete
   */
  void deleteAnnotation(DeleteAnnotationInputData inputData);
}