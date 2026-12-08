package use_case.load_annotations;

import entity.Annotation;
import entity.TextRange;
import java.util.ArrayList;
import java.util.List;

/** Loads saved annotations for a document. */
public final class LoadAnnotationsInteractor implements LoadAnnotationsInputBoundary {
  private final LoadAnnotationsDataAccessInterface dataAccess;
  private final LoadAnnotationsOutputBoundary output;

  /**
   * Creates the interactor.
   *
   * @param annotationDataAccess annotation persistence
   */
  public LoadAnnotationsInteractor(
      final LoadAnnotationsDataAccessInterface annotationDataAccess,
      final LoadAnnotationsOutputBoundary outputBoundary) {
    this.dataAccess = annotationDataAccess;
    this.output = outputBoundary;
  }

  @Override
  public void loadAnnotations(final String documentId) {
    if (documentId == null || documentId.trim().isEmpty()) {
      output.prepareFailView(documentId, "documentId must not be blank");
      return;
    }
    try {
      final List<Annotation> annotations = dataAccess.findByDocument(documentId);
      final List<LoadAnnotationsOutputData.AnnotationData> outputAnnotations =
          new ArrayList<>();
      for (Annotation annotation : annotations) {
        final TextRange range = annotation.getTextRange();
        outputAnnotations.add(
            new LoadAnnotationsOutputData.AnnotationData(
                annotation.getId(),
                annotation.getDocumentId(),
                annotation.getPage(),
                annotation.getX(),
                annotation.getY(),
                annotation.getWidth(),
                annotation.getHeight(),
                annotation.getLatex(),
                annotation.getKind(),
                annotation.getRefersTo(),
                range == null ? null : range.getStart(),
                range == null ? null : range.getEnd()));
      }
      output.prepareSuccessView(new LoadAnnotationsOutputData(documentId, outputAnnotations));
    } catch (RuntimeException exception) {
      final String message = exception.getMessage();
      output.prepareFailView(
          documentId,
          message == null || message.isEmpty() ? "Could not load annotations." : message);
    }
  }
}