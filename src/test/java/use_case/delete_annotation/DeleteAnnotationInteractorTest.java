package use_case.delete_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class DeleteAnnotationInteractorTest {
  @Test
  void deletesAnnotationAndPresentsItsId() {
    final RecordingDataAccess dataAccess = new RecordingDataAccess();
    final RecordingOutput output = new RecordingOutput();
    final DeleteAnnotationInteractor interactor =
        new DeleteAnnotationInteractor(dataAccess, output);

    interactor.deleteAnnotation(new DeleteAnnotationInputData("annotation-1"));

    assertEquals("annotation-1", dataAccess.deletedId);
    assertEquals("annotation-1", output.deletedId);
    assertNull(output.error);
  }

  @Test
  void rejectsBlankAnnotationIdWithoutCallingDataAccess() {
    final RecordingDataAccess dataAccess = new RecordingDataAccess();
    final RecordingOutput output = new RecordingOutput();
    final DeleteAnnotationInteractor interactor =
        new DeleteAnnotationInteractor(dataAccess, output);

    interactor.deleteAnnotation(new DeleteAnnotationInputData(" "));

    assertNull(dataAccess.deletedId);
    assertEquals("No annotation was selected.", output.error);
  }

  private static final class RecordingDataAccess
      implements DeleteAnnotationDataAccessInterface {
    private String deletedId;

    @Override
    public void deleteById(final String annotationId) {
      deletedId = annotationId;
    }
  }

  private static final class RecordingOutput implements DeleteAnnotationOutputBoundary {
    private String deletedId;
    private String error;

    @Override
    public void prepareSuccessView(final DeleteAnnotationOutputData outputData) {
      deletedId = outputData.getAnnotationId();
    }

    @Override
    public void prepareFailView(final String message) {
      error = message;
    }
  }
}
