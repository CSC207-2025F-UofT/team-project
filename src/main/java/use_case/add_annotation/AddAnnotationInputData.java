package use_case.add_annotation;

import entity.AnnotationPosition;

/**
 * Input data for the add annotation use case.
 */
public final class AddAnnotationInputData {
  /** Identifier of the owning document. */
  private final String documentIdentifier;
  /** One-based page number. */
  private final int pageNumber;
  /** Annotation geometry. */
  private final AnnotationPosition position;
  /** LaTeX content. */
  private final String latexContent;
  /** Annotation kind. */
  private final String annotationKind;
  /** Referenced annotation identifier, if any. */
  private final String referencedAnnotationId;

  /**
   * Constructs an AddAnnotationInputData object.
   *
  * @param inputDocumentId the owning document identifier
  * @param inputPage the page number of the annotation
  * @param inputPosition the annotation geometry
  * @param inputLatex the LaTeX representation of the annotation
  * @param inputKind the kind of the annotation
  * @param inputRefersTo the ID of the referenced element
   */
  public AddAnnotationInputData(
      final String inputDocumentId,
      final int inputPage,
      final AnnotationPosition inputPosition,
      final String inputLatex,
      final String inputKind,
      final String inputRefersTo) {
    this.documentIdentifier = inputDocumentId;
    this.pageNumber = inputPage;
    this.position = inputPosition;
    this.latexContent = inputLatex;
    this.annotationKind = inputKind;
    this.referencedAnnotationId = inputRefersTo;
  }

  /** @return the document identifier */
  public String getDocumentId() {
    return documentIdentifier;
  }

  /** @return the page number */
  public int getPage() {
    return pageNumber;
  }

  /** @return the horizontal coordinate */
  public Double getX() {
    return position.getX();
  }

  /** @return the vertical coordinate */
  public Double getY() {
    return position.getY();
  }

  /** @return the annotation width */
  public Double getWidth() {
    return position.getWidth();
  }

  /** @return the annotation height */
  public Double getHeight() {
    return position.getHeight();
  }

  /** @return the LaTeX content */
  public String getLatex() {
    return latexContent;
  }

  /** @return the annotation kind */
  public String getKind() {
    return annotationKind;
  }

  /** @return the referenced element identifier, if any */
  public String getRefersTo() {
    return referencedAnnotationId;
  }
}
