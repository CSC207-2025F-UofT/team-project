package use_case.load_annotations;

import entity.Annotation;
import java.util.List;

/** Loads saved annotations for a document. */
public final class LoadAnnotationsInteractor {
  private final LoadAnnotationsDataAccessInterface dataAccess;

  /**
   * Creates the interactor.
   *
   * @param annotationDataAccess annotation persistence
   */
  public LoadAnnotationsInteractor(
      final LoadAnnotationsDataAccessInterface annotationDataAccess) {
    this.dataAccess = annotationDataAccess;
  }

  /** Returns saved annotations for a document. */
  public List<Annotation> loadForDocument(final String documentId) {
    if (documentId == null || documentId.trim().isEmpty()) {
      throw new IllegalArgumentException("documentId must not be blank");
    }
    return dataAccess.findByDocument(documentId);
  }
}