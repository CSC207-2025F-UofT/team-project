package entity;

import java.util.UUID;

/** A user-authored or generated note positioned on a PDF page. */
public final class Annotation {
  /** Unique annotation identifier. */
  private final String id;
  /** Owning document identifier. */
  private final String documentId;
  /** One-based PDF page number. */
  private final int page;
  /** Horizontal annotation coordinate, if set. */
  private final Double coordinateX;
  /** Vertical annotation coordinate, if set. */
  private final Double coordinateY;
  /** Annotation width, if set. */
  private final Double width;
  /** Annotation height, if set. */
  private final Double height;
  /** LaTeX content. */
  private final String latex;
  /** Annotation kind. This is to distinguish between manual and auto-reference annotations. */
  private final String kind;
  /** Referenced annotation identifier, if any. This is for auto-references. */
  private final String refersTo;

  /**
   * Creates an annotation with a generated ID.
   *
   * @param documentId document identifier
   * @param pageNumber page number
   * @param position annotation geometry
   * @param latexContent LaTeX content
   * @param annotationKind annotation kind
   * @param referencedAnnotationId referenced annotation ID, if any
   */
  public Annotation(
      final String documentId,
      final int pageNumber,
      final AnnotationPosition position,
      final String latexContent,
      final String annotationKind,
      final String referencedAnnotationId) {
    this(
        UUID.randomUUID().toString(),
        documentId,
        pageNumber,
        position,
        latexContent,
        annotationKind,
        referencedAnnotationId);
  }

  /**
   * Creates an annotation with the supplied ID.
   *
   * @param annotationId unique annotation identifier
   * @param documentId document identifier
   * @param pageNumber page number
   * @param annotationPosition annotation geometry
   * @param latexContent LaTeX content
   * @param annotationKind annotation kind
   * @param referencedAnnotationId referenced annotation ID, if any
   */
  public Annotation(
      final String annotationId,
      final String documentId,
      final int pageNumber,
      final AnnotationPosition annotationPosition,
      final String latexContent,
      final String annotationKind,
      final String referencedAnnotationId) {
    this.id = requireNonBlank(annotationId, "id");
    this.documentId = requireNonBlank(documentId, "documentId");
    if (pageNumber < 1) {
      throw new IllegalArgumentException("page must be positive");
    }
    this.page = pageNumber;
    this.coordinateX = annotationPosition.getX();
    this.coordinateY = annotationPosition.getY();
    this.width = annotationPosition.getWidth();
    this.height = annotationPosition.getHeight();
    this.latex = requireNonBlank(latexContent, "latex");
    this.kind = requireNonBlank(annotationKind, "kind");
    if (!"manual".equals(annotationKind)
        && !"auto-reference".equals(annotationKind)) {
      throw new IllegalArgumentException(
          "kind must be manual or auto-reference");
    }
    this.refersTo = referencedAnnotationId;
  }

  /** @return the annotation identifier */
  public String getId() {
    return id;
  }

  /** @return the owning document identifier */
  public String getDocumentId() {
    return documentId;
  }

  /** @return the one-based page number */
  public int getPage() {
    return page;
  }

  /** @return the horizontal coordinate, if set */
  public Double getX() {
    return coordinateX;
  }

  /** @return the vertical coordinate, if set */
  public Double getY() {
    return coordinateY;
  }

  /** @return the annotation width, if set */
  public Double getWidth() {
    return width;
  }

  /** @return the annotation height, if set */
  public Double getHeight() {
    return height;
  }

  /** @return the LaTeX content */
  public String getLatex() {
    return latex;
  }

  /** @return the annotation kind */
  public String getKind() {
    return kind;
  }

  /** @return the referenced annotation identifier, if any */
  public String getRefersTo() {
    return refersTo;
  }

  private static String requireNonBlank(
      final String value, final String field) {
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalArgumentException(field + " must not be blank");
    }
    return value;
  }

  @Override
  public boolean equals(final Object other) {
    return other instanceof Annotation
      && id.equals(((Annotation) other).id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}
