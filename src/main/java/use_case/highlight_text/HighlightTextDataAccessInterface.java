package use_case.highlight_text;

import entity.Annotation;

/** Persistence needed to save a highlight. */
public interface HighlightTextDataAccessInterface {
  /**
   * Saves a highlight annotation.
   *
   * @param annotation the highlight to save
   */
  void save(Annotation annotation);
}
