/* CHECKSTYLE.OFF: PackageName */
package use_case.add_annotation;
/* CHECKSTYLE.ON: PackageName */

/**
 * Defines the input operation for adding an annotation.
 */
public interface AddAnnotationInputBoundary {
  /**
   * Adds an annotation using the provided input data.
   *
   * @param inputData the data needed to add the annotation
   */
  void addAnnotation(AddAnnotationInputData inputData);
}
