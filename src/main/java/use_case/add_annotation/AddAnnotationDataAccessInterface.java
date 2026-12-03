package use_case.add_annotation;

import entity.Annotation;

/**
 * Provides data access operations for saving annotations.
 */
public interface AddAnnotationDataAccessInterface {
  /**
   * Saves an annotation.
   *
   * @param annotation the annotation to save
   */
  void save(Annotation annotation);
}
