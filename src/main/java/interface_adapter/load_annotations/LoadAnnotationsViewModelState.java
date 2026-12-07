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

    /** Creates the display data for one saved annotation. */
    public AnnotationState(
        final String annotationId,
        final int pageNumber,
        final Double coordinateX,
        final Double coordinateY,
        final String latexContent) {
      this.id = annotationId;
      this.page = pageNumber;
      this.x = coordinateX;
      this.y = coordinateY;
      this.latex = latexContent;
    }

    public String getId() { return id; }
    public int getPage() { return page; }
    public Double getX() { return x; }
    public Double getY() { return y; }
    public String getLatex() { return latex; }
  }
}