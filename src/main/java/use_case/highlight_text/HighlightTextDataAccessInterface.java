package use_case.highlight_text;

import entity.Annotation;
import java.util.List;

/** Persistence needed to add and remove highlights. */
public interface HighlightTextDataAccessInterface {
  /**
   * Saves a highlight annotation.
   *
   * @param annotation the highlight to save
   */
  void save(Annotation annotation);

  /**
   * Finds the annotations of a document on one page.
   *
   * @param documentId document identifier
   * @param page one-based page number
   * @return the page's annotations, highlights and notes alike
   */
  List<Annotation> findByDocumentAndPage(String documentId, int page);

  /**
   * Deletes an annotation.
   *
   * @param annotationId identifier of the annotation
   */
  void deleteById(String annotationId);
}
