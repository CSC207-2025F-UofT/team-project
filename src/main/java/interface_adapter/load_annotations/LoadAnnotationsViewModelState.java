package interface_adapter.load_annotations;

import entity.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable result state for loading a document's saved annotations. */
public final class LoadAnnotationsViewModelState {
  private final boolean success;
  private final String documentId;
  private final String message;
  private final List<Annotation> annotations;

  /** Creates a load result snapshot. */
  public LoadAnnotationsViewModelState(
      final boolean loaded,
      final String requestedDocumentId,
      final String statusMessage,
      final List<Annotation> savedAnnotations) {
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
  public List<Annotation> getAnnotations() {
    return annotations;
  }
}