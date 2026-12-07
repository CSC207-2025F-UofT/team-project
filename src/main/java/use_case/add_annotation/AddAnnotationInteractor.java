package use_case.add_annotation;

import entity.Annotation;
import entity.AnnotationPosition;

/**
 * Interactor responsible for adding annotations to documents.
 */
public final class AddAnnotationInteractor
  implements AddAnnotationInputBoundary {
  /** Data access used to persist annotations. */
  private final AddAnnotationDataAccessInterface annotationDataAccess;
  /** Output boundary used to present use-case results. */
  private final AddAnnotationOutputBoundary output;

  /**
   * Constructs an annotation interactor.
   *
  * @param dataAccess the data access object used to save annotations
  * @param outputBoundary boundary used to present use-case results
   */
  public AddAnnotationInteractor(
      final AddAnnotationDataAccessInterface dataAccess,
      final AddAnnotationOutputBoundary outputBoundary) {
    this.annotationDataAccess = dataAccess;
    this.output = outputBoundary;
  }

  @Override
  public void addAnnotation(final AddAnnotationInputData inputData) {
    try {
      Annotation annotation =
          new Annotation(
              inputData.getDocumentId(),
              inputData.getPage(),
              new AnnotationPosition(
                  inputData.getX(),
                  inputData.getY(),
                  inputData.getWidth(),
                  inputData.getHeight()),
              inputData.getLatex(),
              inputData.getKind(),
              inputData.getRefersTo());
      // Reject unmatched math delimiters so a note that cannot be displayed is never stored.
      NoteContentParser.validate(annotation.getLatex());
      annotationDataAccess.save(annotation);
        output.prepareSuccessView(
          new AddAnnotationOutputData(annotation.getId()));
    } catch (RuntimeException exception) {
      output.prepareFailView(exception.getMessage());
    }
  }
}
