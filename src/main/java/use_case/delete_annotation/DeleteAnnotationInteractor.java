package use_case.delete_annotation;

/** Coordinates annotation deletion and presents its result. */
public final class DeleteAnnotationInteractor implements DeleteAnnotationInputBoundary {
  private final DeleteAnnotationDataAccessInterface dataAccess;
  private final DeleteAnnotationOutputBoundary output;

  /**
   * Creates the deletion interactor.
   *
   * @param annotationDataAccess persistence for annotations
   * @param outputBoundary deletion output presenter
   */
  public DeleteAnnotationInteractor(
      final DeleteAnnotationDataAccessInterface annotationDataAccess,
      final DeleteAnnotationOutputBoundary outputBoundary) {
    this.dataAccess = annotationDataAccess;
    this.output = outputBoundary;
  }

  @Override
  public void deleteAnnotation(final DeleteAnnotationInputData inputData) {
    final String annotationId = inputData.getAnnotationId();
    if (annotationId == null || annotationId.trim().isEmpty()) {
      output.prepareFailView("No annotation was selected.");
      return;
    }
    try {
      dataAccess.deleteById(annotationId);
      output.prepareSuccessView(new DeleteAnnotationOutputData(annotationId));
    } catch (RuntimeException exception) {
      final String message = exception.getMessage();
      output.prepareFailView(
          message == null || message.isEmpty() ? "Could not delete annotation." : message);
    }
  }
}