package use_case.load_annotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Output data returned by the load annotations use case. */
public final class LoadAnnotationsOutputData {
  private final String documentId;
  private final List<AnnotationData> annotations;

  /**
   * Creates loaded annotation output.
   *
   * @param requestedDocumentId document identifier
   * @param savedAnnotations annotations belonging to the document
   */
  public LoadAnnotationsOutputData(
      final String requestedDocumentId, final List<AnnotationData> savedAnnotations) {
    this.documentId = requestedDocumentId;
    this.annotations =
        Collections.unmodifiableList(new ArrayList<>(savedAnnotations));
  }

  /** Returns the document identifier. */
  public String getDocumentId() {
    return documentId;
  }

  /** Returns the saved annotations. */
  public List<AnnotationData> getAnnotations() {
    return annotations;
  }

  /** Primitive snapshot of a saved annotation for delivery across the use-case boundary. */
  public static final class AnnotationData {
    private final String id;
    private final String documentId;
    private final int page;
    private final Double x;
    private final Double y;
    private final Double width;
    private final Double height;
    private final String latex;
    private final String kind;
    private final String refersTo;
    private final Integer startGlyph;
    private final Integer endGlyph;

    /** Creates a snapshot of an annotation that is not a highlight. */
    public AnnotationData(
        final String annotationId,
        final String owningDocumentId,
        final int pageNumber,
        final Double coordinateX,
        final Double coordinateY,
        final Double annotationWidth,
        final Double annotationHeight,
        final String latexContent,
        final String annotationKind,
        final String referencedAnnotationId) {
      this(
          annotationId,
          owningDocumentId,
          pageNumber,
          coordinateX,
          coordinateY,
          annotationWidth,
          annotationHeight,
          latexContent,
          annotationKind,
          referencedAnnotationId,
          null,
          null);
    }

    /**
     * Creates an annotation snapshot, including the glyph range of a highlight.
     *
     * @param annotationId annotation identifier
     * @param owningDocumentId document identifier
     * @param pageNumber one-based page
     * @param coordinateX horizontal position, or null
     * @param coordinateY vertical position, or null
     * @param annotationWidth width, or null
     * @param annotationHeight height, or null
     * @param latexContent note content, or the highlighted text
     * @param annotationKind annotation kind
     * @param referencedAnnotationId referenced annotation, or null
     * @param firstGlyph first highlighted glyph, or null if not a highlight
     * @param lastGlyph last highlighted glyph, or null if not a highlight
     */
    public AnnotationData(
        final String annotationId,
        final String owningDocumentId,
        final int pageNumber,
        final Double coordinateX,
        final Double coordinateY,
        final Double annotationWidth,
        final Double annotationHeight,
        final String latexContent,
        final String annotationKind,
        final String referencedAnnotationId,
        final Integer firstGlyph,
        final Integer lastGlyph) {
      this.id = annotationId;
      this.documentId = owningDocumentId;
      this.page = pageNumber;
      this.x = coordinateX;
      this.y = coordinateY;
      this.width = annotationWidth;
      this.height = annotationHeight;
      this.latex = latexContent;
      this.kind = annotationKind;
      this.refersTo = referencedAnnotationId;
      this.startGlyph = firstGlyph;
      this.endGlyph = lastGlyph;
    }

    public String getId() { return id; }
    public String getDocumentId() { return documentId; }
    public int getPage() { return page; }
    public Double getX() { return x; }
    public Double getY() { return y; }
    public Double getWidth() { return width; }
    public Double getHeight() { return height; }
    public String getLatex() { return latex; }
    public String getKind() { return kind; }
    public String getRefersTo() { return refersTo; }

    /** Returns the first highlighted glyph, or null if this is not a highlight. */
    public Integer getStartGlyph() {
      return startGlyph;
    }

    /** Returns the last highlighted glyph, or null if this is not a highlight. */
    public Integer getEndGlyph() {
      return endGlyph;
    }
  }
}