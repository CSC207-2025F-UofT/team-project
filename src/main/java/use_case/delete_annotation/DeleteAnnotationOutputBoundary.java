package use_case.delete_annotation;

/** Output boundary for deleting annotations. */
public interface DeleteAnnotationOutputBoundary {
  /**
   * Presents a successful deletion.
   *
   * @param outputData deleted annotation data
   */
  void prepareSuccessView(DeleteAnnotationOutputData outputData);

  /**
   * Presents a deletion failure.
   *
   * @param message error description
   */
  void prepareFailView(String message);
}