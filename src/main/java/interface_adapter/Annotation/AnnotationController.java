package interface_adapter.Annotation;

import use_case.add_annotation.AddAnnotationInputBoundary;
import use_case.add_annotation.AddAnnotationInputData;

/** Controller for adding annotations to documents. */
public final class AnnotationController {
  private final AddAnnotationInputBoundary inputBoundary;

  /**
   * Creates an annotation controller.
   *
   * @param inputBoundary the boundary that handles annotation requests
   */
  public AnnotationController(AddAnnotationInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  /**
   * Adds an annotation to a document.
   *
   * @param documentId the document identifier
   * @param page the page containing the annotation
   * @param x the horizontal position
   * @param y the vertical position
   * @param width the annotation width
   * @param height the annotation height
   * @param latex the annotation content in LaTeX
   * @param kind the annotation kind
   * @param refersTo the identifier of the item this annotation refers to
   */
  public void addAnnotation(
      String documentId,
      int page,
      Double x,
      Double y,
      Double width,
      Double height,
      String latex,
      String kind,
      String refersTo) {
    inputBoundary.addAnnotation(
        new AddAnnotationInputData(documentId, page, x, y, width, height, latex, kind, refersTo));
  }
}
