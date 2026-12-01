package use_case.AddAnnotation;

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
