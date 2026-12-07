package use_case.load_annotations;

import entity.Annotation;
import java.util.List;

/** Reads saved annotations for a document. */
public interface LoadAnnotationsDataAccessInterface {
  /**
   * Finds all annotations owned by a document.
   *
   * @param documentId document identifier
   * @return saved annotations
   */
  List<Annotation> findByDocument(String documentId);
}