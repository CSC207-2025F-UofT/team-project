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

    /** Creates an annotation snapshot. */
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
  }
}