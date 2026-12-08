package interface_adapter.load_annotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable result state for loading a document's saved annotations. */
public final class LoadAnnotationsViewModelState {
  private final boolean success;
  private final String documentId;
  private final String message;
  private final List<AnnotationState> annotations;

  /** Creates a load result snapshot. */
  public LoadAnnotationsViewModelState(
      final boolean loaded,
      final String requestedDocumentId,
      final String statusMessage,
      final List<AnnotationState> savedAnnotations) {
    this.success = loaded;
    this.documentId = requestedDocumentId;
    this.message = statusMessage;
    this.annotations =
        Collections.unmodifiableList(new ArrayList<>(savedAnnotations));
  }

  /** Returns whether loading succeeded. */
  public boolean isSuccess() {
    return success;
  }

  /** Returns the requested document ID. */
  public String getDocumentId() {
    return documentId;
  }

  /** Returns the load status or failure message. */
  public String getMessage() {
    return message;
  }

  /** Returns the loaded annotations. */
  public List<AnnotationState> getAnnotations() {
    return annotations;
  }

  /** UI-facing values needed to display one saved annotation. */
  public static final class AnnotationState {
    private final String id;
    private final int page;
    private final Double x;
    private final Double y;
    private final String latex;
    private final Integer startGlyph;
    private final Integer endGlyph;

    /** Creates the display data for one saved note. */
    public AnnotationState(
        final String annotationId,
        final int pageNumber,
        final Double coordinateX,
        final Double coordinateY,
        final String latexContent) {
      this(annotationId, pageNumber, coordinateX, coordinateY, latexContent, null, null);
    }

    /**
     * Creates the display data for one saved note or highlight.
     *
     * @param annotationId annotation identifier
     * @param pageNumber one-based page
     * @param coordinateX horizontal position, or null
     * @param coordinateY vertical position, or null
     * @param latexContent note content, or the highlighted text
     * @param firstGlyph first highlighted glyph, or null if not a highlight
     * @param lastGlyph last highlighted glyph, or null if not a highlight
     */
    public AnnotationState(
        final String annotationId,
        final int pageNumber,
        final Double coordinateX,
        final Double coordinateY,
        final String latexContent,
        final Integer firstGlyph,
        final Integer lastGlyph) {
      this.id = annotationId;
      this.page = pageNumber;
      this.x = coordinateX;
      this.y = coordinateY;
      this.latex = latexContent;
      this.startGlyph = firstGlyph;
      this.endGlyph = lastGlyph;
    }

    public String getId() { return id; }
    public int getPage() { return page; }
    public Double getX() { return x; }
    public Double getY() { return y; }
    public String getLatex() { return latex; }

    /** Returns whether this is a highlight rather than a note. */
    public boolean isHighlight() {
      return startGlyph != null && endGlyph != null;
    }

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