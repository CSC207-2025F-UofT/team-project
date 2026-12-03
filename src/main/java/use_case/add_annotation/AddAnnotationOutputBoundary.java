package use_case.add_annotation;

/**
 * Output boundary for the add annotation use case.
 */
public interface AddAnnotationOutputBoundary {
  /**
   * Presents the result of successfully adding an annotation.
   *
   * @param outputData the annotation output data
   */
  void prepareSuccessView(AddAnnotationOutputData outputData);

  /**
   * Presents an error encountered while adding an annotation.
   *
   * @param error the error message
   */
  void prepareFailView(String error);
}
