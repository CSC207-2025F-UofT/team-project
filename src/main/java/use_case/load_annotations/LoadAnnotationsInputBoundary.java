package use_case.load_annotations;

/** Input boundary for loading a document's annotations. */
public interface LoadAnnotationsInputBoundary {
  /**
   * Loads annotations for the requested document.
   *
   * @param documentId document identifier
   */
  void loadAnnotations(String documentId);
}