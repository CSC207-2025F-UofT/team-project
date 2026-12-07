package use_case.load_annotations;

import entity.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Output data returned by the load annotations use case. */
public final class LoadAnnotationsOutputData {
  private final String documentId;
  private final List<Annotation> annotations;

  /**
   * Creates loaded annotation output.
   *
   * @param requestedDocumentId document identifier
   * @param savedAnnotations annotations belonging to the document
   */
  public LoadAnnotationsOutputData(
      final String requestedDocumentId, final List<Annotation> savedAnnotations) {
    this.documentId = requestedDocumentId;
    this.annotations =
        Collections.unmodifiableList(new ArrayList<>(savedAnnotations));
  }

  /** Returns the document identifier. */
  public String getDocumentId() {
    return documentId;
  }

  /** Returns the saved annotations. */
  public List<Annotation> getAnnotations() {
    return annotations;
  }
}