package interface_adapter.load_annotations;

import use_case.load_annotations.LoadAnnotationsInputBoundary;

/** Controller for loading a document's saved annotations. */
public final class LoadAnnotationsController {
  private final LoadAnnotationsInputBoundary inputBoundary;

  /**
   * Creates the controller.
   *
   * @param loadInteractor annotation loading use case
   */
  public LoadAnnotationsController(final LoadAnnotationsInputBoundary boundary) {
    this.inputBoundary = boundary;
  }

  /** Requests loading all saved annotations for a document. */
  public void loadForDocument(final String documentId) {
    inputBoundary.loadAnnotations(documentId);
  }
}