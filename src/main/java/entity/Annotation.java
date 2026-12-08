package entity;

import java.util.UUID;

/**
 * A user-authored or generated note positioned on a PDF page.
 *
 * <p>A highlight is an annotation of kind {@value #HIGHLIGHT_KIND}. It marks a range of
 * glyphs on the page and its content is the text of those glyphs, as it would be copied.
 */
public final class Annotation {
  /** Kind of a note the user typed. */
  public static final String MANUAL_KIND = "manual";
  /** Kind of a note created from a detected reference. */
  public static final String AUTO_REFERENCE_KIND = "auto-reference";
  /** Kind of a highlight over text on the page. */
  public static final String HIGHLIGHT_KIND = "highlight";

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
  /** Highlighted glyphs, set only for highlights. */
  private final TextRange textRange;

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
    this(
        annotationId,
        documentId,
        pageNumber,
        annotationPosition,
        latexContent,
        annotationKind,
        referencedAnnotationId,
        null);
  }

  /**
   * Creates an annotation with the supplied ID and, for a highlight, its glyph range.
   *
   * @param annotationId unique annotation identifier
   * @param documentId document identifier
   * @param pageNumber page number
   * @param annotationPosition annotation geometry
   * @param latexContent LaTeX content, or the highlighted text for a highlight
   * @param annotationKind annotation kind
   * @param referencedAnnotationId referenced annotation ID, if any
   * @param highlightedRange highlighted glyphs; required for a highlight, null otherwise
   */
  public Annotation(
      final String annotationId,
      final String documentId,
      final int pageNumber,
      final AnnotationPosition annotationPosition,
      final String latexContent,
      final String annotationKind,
      final String referencedAnnotationId,
      final TextRange highlightedRange) {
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
    if (!MANUAL_KIND.equals(annotationKind)
        && !AUTO_REFERENCE_KIND.equals(annotationKind)
        && !HIGHLIGHT_KIND.equals(annotationKind)) {
      throw new IllegalArgumentException(
          "kind must be manual, auto-reference or highlight");
    }
    if (HIGHLIGHT_KIND.equals(annotationKind) != (highlightedRange != null)) {
      throw new IllegalArgumentException(
          "a text range is required for a highlight and allowed only for a highlight");
    }
    this.refersTo = referencedAnnotationId;
    this.textRange = highlightedRange;
  }

  /**
   * Creates a highlight with a generated ID.
   *
   * @param documentId document identifier
   * @param pageNumber page number
   * @param bounds box around the highlighted text, in page fractions
   * @param text the highlighted text, as it would be copied
   * @param range the highlighted glyphs
   * @return the highlight
   */
  public static Annotation highlight(
      final String documentId,
      final int pageNumber,
      final AnnotationPosition bounds,
      final String text,
      final TextRange range) {
    return new Annotation(
        UUID.randomUUID().toString(),
        documentId,
        pageNumber,
        bounds,
        text,
        HIGHLIGHT_KIND,
        null,
        range);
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

  /** Returns the highlighted glyphs, or null if this is not a highlight. */
  public TextRange getTextRange() {
    return textRange;
  }

  /** Returns whether this annotation is a highlight. */
  public boolean isHighlight() {
    return textRange != null;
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
