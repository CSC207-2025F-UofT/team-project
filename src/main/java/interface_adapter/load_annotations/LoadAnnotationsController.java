package interface_adapter.load_annotations;

import entity.Annotation;
import java.util.List;
import use_case.load_annotations.LoadAnnotationsInteractor;

/** Controller for loading a document's saved annotations. */
public final class LoadAnnotationsController {
  private final LoadAnnotationsInteractor interactor;

  /**
   * Creates the controller.
   *
   * @param loadInteractor annotation loading use case
   */
  public LoadAnnotationsController(final LoadAnnotationsInteractor loadInteractor) {
    this.interactor = loadInteractor;
  }

  /** Loads all saved annotations for a document. */
  public List<Annotation> loadForDocument(final String documentId) {
    return interactor.loadForDocument(documentId);
  }
}