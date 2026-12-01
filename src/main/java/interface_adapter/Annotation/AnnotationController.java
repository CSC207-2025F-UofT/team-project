package interface_adapter.Annotation;

import entity.AnnotationPosition;
import use_case.add_annotation.AddAnnotationInputBoundary;
import use_case.add_annotation.AddAnnotationInputData;
import use_case.add_annotation.AnnotationPositionInputData;

/** Controller for adding annotations to documents. */
public final class AnnotationController {
  /** Boundary that receives annotation requests. */
  private final AddAnnotationInputBoundary inputBoundary;

  /**
   * Creates an annotation controller.
   *
   * @param boundary the boundary that handles annotation requests
   */
  public AnnotationController(final AddAnnotationInputBoundary boundary) {
    this.inputBoundary = boundary;
  }

  /**
   * Adds an annotation to a document.
   *
   * @param documentId the document identifier
   * @param page the page containing the annotation
   * @param position the annotation geometry
   * @param latex the annotation content in LaTeX
   * @param kind the annotation kind
   * @param refersTo the identifier of the item this annotation refers to
   */
  public void addAnnotation(
      final String documentId,
      final int page,
      final AnnotationPosition position,
      final String latex,
      final String kind,
      final String refersTo) {
    inputBoundary.addAnnotation(
      new AddAnnotationInputData(
        documentId,
        page,
        new AnnotationPositionInputData(
            position.getX(),
            position.getY(),
            position.getWidth(),
            position.getHeight()),
        latex,
        kind,
        refersTo));
  }
}
