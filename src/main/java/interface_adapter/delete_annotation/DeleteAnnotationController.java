package interface_adapter.delete_annotation;

import use_case.delete_annotation.DeleteAnnotationInputBoundary;
import use_case.delete_annotation.DeleteAnnotationInputData;

/** Controller for deleting a saved annotation. */
public final class DeleteAnnotationController {
  private final DeleteAnnotationInputBoundary inputBoundary;

  /**
   * Creates the controller.
   *
   * @param boundary use-case input boundary
   */
  public DeleteAnnotationController(final DeleteAnnotationInputBoundary boundary) {
    this.inputBoundary = boundary;
  }

  /** Requests deletion of the annotation with the supplied ID. */
  public void deleteAnnotation(final String annotationId) {
    inputBoundary.deleteAnnotation(new DeleteAnnotationInputData(annotationId));
  }
}